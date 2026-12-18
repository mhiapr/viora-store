package ir.platform.order.application;

import ir.platform.inventory.contracts.port.InventoryPort;
import ir.platform.notification.contracts.port.TelegramPort;
import ir.platform.wallet.contracts.port.WalletPort;
import ir.platform.order.contracts.dto.OrderResponse;
import ir.platform.order.contracts.dto.PlaceOrderItemRequest;
import ir.platform.order.contracts.dto.PlaceOrderRequest;
import ir.platform.order.domain.model.OrderHeader;
import ir.platform.order.domain.model.OrderItem;
import ir.platform.order.domain.model.OrderStatus;
import ir.platform.order.domain.model.SubOrder;
import ir.platform.order.domain.model.SubOrderStatus;
import ir.platform.order.infrastructure.persistence.OrderHeaderJpaRepository;
import ir.platform.order.infrastructure.persistence.OrderItemJpaRepository;
import ir.platform.order.infrastructure.persistence.OrderStatusHistoryJpaRepository;
import ir.platform.order.infrastructure.persistence.SubOrderJpaRepository;
import ir.platform.shared.kernel.exception.BusinessRuleViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderServiceTest {

    private OrderHeaderJpaRepository orders;
    private SubOrderJpaRepository subOrders;
    private OrderItemJpaRepository items;
    private OrderStatusHistoryJpaRepository history;
    private InventoryPort inventory;
    private WalletPort wallet;
    private TelegramPort telegram;
    private OrderService service;

    @BeforeEach
    void setUp() {
        orders = mock(OrderHeaderJpaRepository.class);
        subOrders = mock(SubOrderJpaRepository.class);
        items = mock(OrderItemJpaRepository.class);
        history = mock(OrderStatusHistoryJpaRepository.class);
        inventory = mock(InventoryPort.class);
        wallet = mock(WalletPort.class);
        telegram = mock(TelegramPort.class);
        service = new OrderService(orders, subOrders, items, history, inventory, wallet, telegram, event -> { });
        when(inventory.isTracked(any())).thenReturn(true);
        when(orders.save(any(OrderHeader.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(subOrders.findByOrderId(any())).thenReturn(List.of());
        when(items.findBySubOrderId(any())).thenReturn(List.of());
    }

    @Test
    void placeOrderComputesTotalsAndReservesStock() {
        when(orders.findByIdempotencyKey("key-1")).thenReturn(Optional.empty());
        UUID vendorRefId = UUID.randomUUID();
        PlaceOrderRequest request = new PlaceOrderRequest(
                "key-1",
                Map.of("city", "Tehran"),
                List.of(
                        new PlaceOrderItemRequest("TSHIRT-BLK-M", "Cotton T-Shirt",
                                new BigDecimal("450000"), "IRR", 2, vendorRefId),
                        new PlaceOrderItemRequest("TSHIRT-BLK-L", "Cotton T-Shirt",
                                new BigDecimal("450000"), "IRR", 1, vendorRefId)));

        OrderResponse response = service.placeOrder(UUID.randomUUID(), request);

        assertThat(response.status()).isEqualTo(OrderStatus.AWAITING_PAYMENT.name());
        assertThat(response.totalAmount()).isEqualByComparingTo("1350000");
        assertThat(response.currency()).isEqualTo("IRR");
        verify(inventory).reserve(eq("TSHIRT-BLK-M"), eq(2), any());
        verify(inventory).reserve(eq("TSHIRT-BLK-L"), eq(1), any());
        verify(history).save(any());
    }

    @Test
    void placeOrderIsIdempotent() {
        OrderHeader existing = order(OrderStatus.AWAITING_PAYMENT);
        when(orders.findByIdempotencyKey("key-2")).thenReturn(Optional.of(existing));
        PlaceOrderRequest request = new PlaceOrderRequest(
                "key-2",
                Map.of(),
                List.of(new PlaceOrderItemRequest("SKU", "Title",
                        new BigDecimal("1000"), "IRR", 1, UUID.randomUUID())));

        service.placeOrder(UUID.randomUUID(), request);

        verify(orders, never()).save(any(OrderHeader.class));
        verify(inventory, never()).reserve(any(), anyInt(), any());
    }

    @Test
    void cancelReleasesReservedStock() {
        UUID userId = UUID.randomUUID();
        OrderHeader order = order(OrderStatus.AWAITING_PAYMENT);
        OrderItem item = item(order.getSubOrders().get(0), "SKU-REL", 2);
        when(orders.findByIdAndUserRefId(order.getId(), userId)).thenReturn(Optional.of(order));
        when(subOrders.findByOrderId(order.getId())).thenReturn(order.getSubOrders());
        when(items.findBySubOrderId(item.getSubOrder().getId())).thenReturn(List.of(item));

        OrderResponse response = service.cancel(userId, order.getId());

        assertThat(response.status()).isEqualTo(OrderStatus.CANCELLED.name());
        verify(inventory).releaseByReference(item.getId());
    }

    @Test
    void cancelRejectsPaidOrder() {
        UUID userId = UUID.randomUUID();
        OrderHeader order = order(OrderStatus.PAID);
        when(orders.findByIdAndUserRefId(order.getId(), userId)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service.cancel(userId, order.getId()))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("Paid orders cannot be cancelled");
    }

    @Test
    void markPaidConsumesReservedStock() {
        OrderHeader order = order(OrderStatus.AWAITING_PAYMENT);
        SubOrder subOrder = order.getSubOrders().get(0);
        OrderItem item = item(subOrder, "SKU-PAID", 1);
        when(orders.findById(order.getId())).thenReturn(Optional.of(order));
        when(subOrders.findByOrderId(order.getId())).thenReturn(List.of(subOrder));
        when(items.findBySubOrderId(subOrder.getId())).thenReturn(List.of(item));

        service.markPaid(order.getId());

        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(subOrder.getStatus()).isEqualTo(SubOrderStatus.PAID);
        verify(inventory).consumeByReference(item.getId());
    }

    @Test
    void markPaidIsNoOpForAlreadyPaidOrder() {
        OrderHeader order = order(OrderStatus.PAID);
        when(orders.findById(order.getId())).thenReturn(Optional.of(order));

        service.markPaid(order.getId());

        verify(inventory, never()).consumeByReference(any());
    }

    @Test
    void markPaidRejectsCancelledOrder() {
        OrderHeader order = order(OrderStatus.CANCELLED);
        when(orders.findById(order.getId())).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service.markPaid(order.getId()))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("cancelled");
    }

    @Test
    void changeStatusToCancelledReleasesStock() {
        OrderHeader order = order(OrderStatus.AWAITING_PAYMENT);
        SubOrder subOrder = order.getSubOrders().get(0);
        OrderItem item = item(subOrder, "SKU-ADMIN", 3);
        when(orders.findById(order.getId())).thenReturn(Optional.of(order));
        when(subOrders.findByOrderId(order.getId())).thenReturn(List.of(subOrder));
        when(items.findBySubOrderId(subOrder.getId())).thenReturn(List.of(item));

        service.changeStatus(order.getId(), OrderStatus.CANCELLED, UUID.randomUUID());

        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(subOrder.getStatus()).isEqualTo(SubOrderStatus.CANCELLED);
        verify(inventory).releaseByReference(item.getId());
    }

    private OrderHeader order(OrderStatus status) {
        OrderHeader order = new OrderHeader();
        TestEntityInitializer.initialize(order);
        order.setOrderStatus(status);
        order.setTotalAmount(new BigDecimal("900000"));
        order.setTotalCurrency("IRR");
        order.setIdempotencyKey("key");
        SubOrder subOrder = new SubOrder();
        TestEntityInitializer.initialize(subOrder);
        subOrder.setOrder(order);
        subOrder.setVendorRefId(UUID.randomUUID());
        subOrder.setStatus(SubOrderStatus.PLACED);
        subOrder.setCommissionRate(new BigDecimal("10.00"));
        subOrder.setCommissionAmount(new BigDecimal("90000"));
        subOrder.setCommissionCurrency("IRR");
        subOrder.setSubtotalAmount(new BigDecimal("900000"));
        subOrder.setSubtotalCurrency("IRR");
        order.getSubOrders().add(subOrder);
        return order;
    }

    private OrderItem item(SubOrder subOrder, String sku, int quantity) {
        OrderItem item = new OrderItem();
        TestEntityInitializer.initialize(item);
        item.setSubOrder(subOrder);
        item.setSkuSnapshot(sku);
        item.setProductTitleSnapshot("Title");
        item.setUnitPriceAmount(new BigDecimal("450000"));
        item.setUnitPriceCurrency("IRR");
        item.setQuantity(quantity);
        item.setLineTotalAmount(new BigDecimal("450000").multiply(BigDecimal.valueOf(quantity)));
        item.setLineTotalCurrency("IRR");
        return item;
    }
}
