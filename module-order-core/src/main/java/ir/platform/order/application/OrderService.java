package ir.platform.order.application;

import ir.platform.shared.kernel.i18n.Messages;

import ir.platform.order.contracts.dto.OrderItemResponse;
import ir.platform.order.contracts.dto.OrderResponse;
import ir.platform.order.contracts.dto.PlaceOrderItemRequest;
import ir.platform.order.contracts.dto.PlaceOrderRequest;
import ir.platform.order.contracts.dto.SubOrderResponse;
import ir.platform.order.contracts.event.OrderPaidEvent;
import ir.platform.order.contracts.event.OrderPlacedEvent;
import ir.platform.order.domain.model.OrderHeader;
import ir.platform.order.domain.model.OrderItem;
import ir.platform.order.domain.model.OrderStatus;
import ir.platform.order.domain.model.OrderStatusHistory;
import ir.platform.order.domain.model.SubOrder;
import ir.platform.order.domain.model.SubOrderStatus;
import ir.platform.order.infrastructure.persistence.OrderHeaderJpaRepository;
import ir.platform.order.infrastructure.persistence.OrderItemJpaRepository;
import ir.platform.order.infrastructure.persistence.OrderStatusHistoryJpaRepository;
import ir.platform.order.infrastructure.persistence.SubOrderJpaRepository;
import ir.platform.inventory.contracts.port.InventoryPort;
import ir.platform.notification.contracts.port.TelegramPort;
import ir.platform.wallet.contracts.port.WalletPort;
import ir.platform.shared.kernel.exception.BusinessRuleViolationException;
import ir.platform.shared.kernel.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class OrderService {

    private static final BigDecimal DEFAULT_COMMISSION_RATE = new BigDecimal("10.00");
    private static final BigDecimal CASHBACK_RATE = new BigDecimal("1.00");

    private final OrderHeaderJpaRepository orders;
    private final SubOrderJpaRepository subOrders;
    private final OrderItemJpaRepository items;
    private final OrderStatusHistoryJpaRepository history;
    private final InventoryPort inventory;
    private final WalletPort wallet;
    private final TelegramPort telegramPort;
    private final ApplicationEventPublisher events;

    public OrderService(OrderHeaderJpaRepository orders,
                        SubOrderJpaRepository subOrders,
                        OrderItemJpaRepository items,
                        OrderStatusHistoryJpaRepository history,
                        InventoryPort inventory,
                        WalletPort wallet,
                        TelegramPort telegramPort,
                        ApplicationEventPublisher events) {
        this.orders = orders;
        this.subOrders = subOrders;
        this.items = items;
        this.history = history;
        this.inventory = inventory;
        this.wallet = wallet;
        this.telegramPort = telegramPort;
        this.events = events;
    }

    @Transactional
    public OrderResponse placeOrder(UUID userId, PlaceOrderRequest request) {
        return orders.findByIdempotencyKey(request.idempotencyKey())
                .map(this::toResponse)
                .orElseGet(() -> createOrder(userId, request));
    }

    private OrderResponse createOrder(UUID userId, PlaceOrderRequest request) {
        Map<UUID, List<PlaceOrderItemRequest>> byVendor = new LinkedHashMap<>();
        for (PlaceOrderItemRequest item : request.items()) {
            byVendor.computeIfAbsent(item.vendorRefId(), key -> new ArrayList<>()).add(item);
        }

        String currency = request.items().stream()
                .map(item -> item.currency() == null || item.currency().isBlank() ? "IRR" : item.currency())
                .findFirst()
                .orElse("IRR");

        OrderHeader order = new OrderHeader();
        order.setUserRefId(userId);
        order.setIdempotencyKey(request.idempotencyKey());
        order.setShippingAddressSnapshot(request.shippingAddress() == null ? Map.of() : request.shippingAddress());
        order.setOrderStatus(OrderStatus.AWAITING_PAYMENT);
        order.setTotalCurrency(currency);

        BigDecimal grandTotal = BigDecimal.ZERO;
        for (Map.Entry<UUID, List<PlaceOrderItemRequest>> entry : byVendor.entrySet()) {
            SubOrder subOrder = new SubOrder();
            subOrder.setOrder(order);
            subOrder.setVendorRefId(entry.getKey());
            subOrder.setStatus(SubOrderStatus.PLACED);
            subOrder.setCommissionRate(DEFAULT_COMMISSION_RATE);
            subOrder.setCommissionCurrency(currency);
            subOrder.setSubtotalCurrency(currency);

            BigDecimal subtotal = BigDecimal.ZERO;
            for (PlaceOrderItemRequest itemRequest : entry.getValue()) {
                String itemCurrency = itemRequest.currency() == null || itemRequest.currency().isBlank()
                        ? currency
                        : itemRequest.currency();
                BigDecimal lineTotal = itemRequest.unitPriceAmount()
                        .multiply(BigDecimal.valueOf(itemRequest.quantity()));

                OrderItem item = new OrderItem();
                item.setSubOrder(subOrder);
                item.setSkuSnapshot(itemRequest.sku());
                item.setProductTitleSnapshot(itemRequest.productTitle());
                item.setUnitPriceAmount(itemRequest.unitPriceAmount());
                item.setUnitPriceCurrency(itemCurrency);
                item.setQuantity(itemRequest.quantity());
                item.setLineTotalAmount(lineTotal);
                item.setLineTotalCurrency(itemCurrency);
                subOrder.getItems().add(item);

                subtotal = subtotal.add(lineTotal);
            }
            subOrder.setSubtotalAmount(subtotal);
            subOrder.setCommissionAmount(subtotal.multiply(DEFAULT_COMMISSION_RATE)
                    .divide(BigDecimal.valueOf(100)));
            order.getSubOrders().add(subOrder);
            grandTotal = grandTotal.add(subtotal);
        }

        order.setTotalAmount(grandTotal);
        orders.save(order);
        reserveStock(order);
        recordHistory(order.getId(), null, null, OrderStatus.AWAITING_PAYMENT.name(), userId);
        telegramPort.sendToUser(userId, invoiceMessage(order));
        events.publishEvent(new OrderPlacedEvent(order.getId(), userId, order.getTotalAmount(), order.getTotalCurrency()));
        return toResponse(order);
    }

    private void reserveStock(OrderHeader order) {
        for (SubOrder subOrder : order.getSubOrders()) {
            for (OrderItem item : subOrder.getItems()) {
                if (inventory.isTracked(item.getSkuSnapshot())) {
                    inventory.reserve(item.getSkuSnapshot(), item.getQuantity(), item.getId());
                }
            }
        }
    }

    @Transactional(readOnly = true)
    public OrderResponse get(UUID userId, UUID orderId) {
        return toResponse(orders.findByIdAndUserRefId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found")));
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> list(UUID userId, Pageable pageable) {
        return orders.findByUserRefIdOrderByCreatedAtDesc(userId, pageable).map(this::toResponse);
    }

    @Transactional
    public void markPaid(UUID orderId) {
        OrderHeader order = orders.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (order.getOrderStatus() == OrderStatus.PAID) {
            return;
        }
        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new BusinessRuleViolationException("Cannot pay a cancelled order", "ORDER_CANCELLED");
        }
        String previous = order.getOrderStatus().name();
        order.setOrderStatus(OrderStatus.PAID);
        orders.save(order);
        for (SubOrder subOrder : subOrders.findByOrderId(orderId)) {
            subOrder.setStatus(SubOrderStatus.PAID);
            subOrders.save(subOrder);
        }
        forEachItem(orderId, item -> inventory.consumeByReference(item.getId()));
        creditCashback(order);
        recordHistory(orderId, null, previous, OrderStatus.PAID.name(), null);
        telegramPort.sendToUser(order.getUserRefId(), paidMessage(order));
        events.publishEvent(new OrderPaidEvent(orderId, order.getUserRefId(), order.getTotalAmount(), order.getTotalCurrency()));
    }

    private String invoiceMessage(OrderHeader order) {
        StringBuilder builder = new StringBuilder();
        builder.append(Messages.get("order.invoice.header")).append("\n");
        builder.append(Messages.get("order.invoice.orderNumber", shortId(order.getId()))).append("\n");
        builder.append(Messages.get("order.invoice.status")).append("\n");
        builder.append(Messages.get("order.invoice.items")).append("\n");
        for (SubOrder subOrder : order.getSubOrders()) {
            for (OrderItem item : subOrder.getItems()) {
                builder.append(Messages.get("order.invoice.item",
                        item.getProductTitleSnapshot(),
                        item.getQuantity(),
                        item.getLineTotalAmount(),
                        item.getLineTotalCurrency())).append("\n");
            }
        }
        builder.append(Messages.get("order.invoice.total", order.getTotalAmount(), order.getTotalCurrency()));
        return builder.toString();
    }

    private String paidMessage(OrderHeader order) {
        return Messages.get("order.paid.message",
                shortId(order.getId()), order.getTotalAmount(), order.getTotalCurrency());
    }

    private static String shortId(UUID id) {
        return id == null ? "-" : id.toString().substring(0, 8);
    }

    private void creditCashback(OrderHeader order) {
        if (order.getUserRefId() == null || order.getTotalAmount() == null
                || order.getTotalAmount().signum() <= 0) {
            return;
        }
        BigDecimal cashback = order.getTotalAmount()
                .multiply(CASHBACK_RATE)
                .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);
        if (cashback.signum() <= 0) {
            return;
        }
        wallet.credit(order.getUserRefId(), cashback, "CASHBACK", order.getId());
    }

    @Transactional
    public OrderResponse cancel(UUID userId, UUID orderId) {
        OrderHeader order = orders.findByIdAndUserRefId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (order.getOrderStatus() == OrderStatus.PAID) {
            throw new BusinessRuleViolationException("Paid orders cannot be cancelled here", "ORDER_ALREADY_PAID");
        }
        String previous = order.getOrderStatus().name();
        order.setOrderStatus(OrderStatus.CANCELLED);
        orders.save(order);
        forEachItem(orderId, item -> inventory.releaseByReference(item.getId()));
        recordHistory(orderId, null, previous, OrderStatus.CANCELLED.name(), userId);
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public Page<OrderHeader> listAll(OrderStatus status, Pageable pageable) {
        return status == null
                ? orders.findAllByOrderByCreatedAtDesc(pageable)
                : orders.findByOrderStatusOrderByCreatedAtDesc(status, pageable);
    }

    @Transactional
    public OrderHeader changeStatus(UUID orderId, OrderStatus target, UUID actor) {
        OrderHeader order = orders.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        OrderStatus previous = order.getOrderStatus();
        if (previous == target) {
            return order;
        }
        order.setOrderStatus(target);
        orders.save(order);
        SubOrderStatus targetSubOrderStatus = switch (target) {
            case PAID -> SubOrderStatus.PAID;
            case CANCELLED -> SubOrderStatus.CANCELLED;
            default -> null;
        };
        if (targetSubOrderStatus != null) {
            for (SubOrder subOrder : subOrders.findByOrderId(orderId)) {
                subOrder.setStatus(targetSubOrderStatus);
                subOrders.save(subOrder);
            }
        }
        if (target == OrderStatus.PAID) {
            forEachItem(orderId, item -> inventory.consumeByReference(item.getId()));
        } else if (target == OrderStatus.CANCELLED) {
            forEachItem(orderId, item -> inventory.releaseByReference(item.getId()));
        }
        recordHistory(orderId, null, previous.name(), target.name(), actor);
        return order;
    }

    private void forEachItem(UUID orderId, java.util.function.Consumer<OrderItem> action) {
        for (SubOrder subOrder : subOrders.findByOrderId(orderId)) {
            for (OrderItem item : items.findBySubOrderId(subOrder.getId())) {
                action.accept(item);
            }
        }
    }

    @Transactional(readOnly = true)
    public long countAll() {
        return orders.count();
    }

    @Transactional(readOnly = true)
    public BigDecimal totalAmountByStatus(OrderStatus status) {
        return orders.sumTotalAmountByStatus(status);
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countByStatus() {
        Map<String, Long> result = new LinkedHashMap<>();
        for (OrderStatus status : OrderStatus.values()) {
            result.put(status.name(), 0L);
        }
        for (Object[] row : orders.countGroupByStatus()) {
            result.put(((OrderStatus) row[0]).name(), ((Number) row[1]).longValue());
        }
        return result;
    }

    private void recordHistory(UUID orderId, UUID subOrderId, String from, String to, UUID actor) {
        OrderStatusHistory entry = new OrderStatusHistory();
        entry.setOrderId(orderId);
        entry.setSubOrderId(subOrderId);
        entry.setFromStatus(from);
        entry.setToStatus(to);
        entry.setChangedByRefId(actor);
        history.save(entry);
    }

    private OrderResponse toResponse(OrderHeader order) {
        List<SubOrderResponse> subOrderResponses = subOrders.findByOrderId(order.getId()).stream()
                .map(subOrder -> new SubOrderResponse(
                        subOrder.getId(),
                        subOrder.getVendorRefId(),
                        subOrder.getStatus().name(),
                        subOrder.getTrackingCode(),
                        subOrder.getSubtotalAmount(),
                        subOrder.getSubtotalCurrency(),
                        items.findBySubOrderId(subOrder.getId()).stream()
                                .map(item -> new OrderItemResponse(
                                        item.getId(),
                                        item.getSkuSnapshot(),
                                        item.getProductTitleSnapshot(),
                                        item.getUnitPriceAmount(),
                                        item.getUnitPriceCurrency(),
                                        item.getQuantity(),
                                        item.getLineTotalAmount()))
                                .toList()))
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getOrderStatus().name(),
                order.getTotalAmount(),
                order.getTotalCurrency(),
                order.getCreatedAt(),
                subOrderResponses);
    }
}
