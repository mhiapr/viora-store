package ir.platform.cart.application;

import ir.platform.shared.kernel.i18n.Messages;

import ir.platform.cart.contracts.dto.AddCartItemRequest;
import ir.platform.cart.contracts.dto.CartItemResponse;
import ir.platform.cart.contracts.dto.CartResponse;
import ir.platform.cart.domain.model.Cart;
import ir.platform.cart.domain.model.CartItem;
import ir.platform.cart.infrastructure.persistence.CartItemJpaRepository;
import ir.platform.cart.infrastructure.persistence.CartJpaRepository;
import ir.platform.inventory.contracts.port.InventoryPort;
import ir.platform.notification.contracts.port.TelegramPort;
import ir.platform.shared.kernel.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class CartService {

    private static final String ACTIVE = "ACTIVE";

    private final CartJpaRepository carts;
    private final CartItemJpaRepository items;
    private final InventoryPort inventory;
    private final TelegramPort telegramPort;
    private final int lowStockNotifyThreshold;

    public CartService(CartJpaRepository carts,
                       CartItemJpaRepository items,
                       InventoryPort inventory,
                       TelegramPort telegramPort,
                       @Value("${app.telegram.low-stock-threshold:5}") int lowStockNotifyThreshold) {
        this.carts = carts;
        this.items = items;
        this.inventory = inventory;
        this.telegramPort = telegramPort;
        this.lowStockNotifyThreshold = lowStockNotifyThreshold;
    }

    @Transactional
    public CartResponse getOrCreate(UUID userId, String sessionToken) {
        return toResponse(resolveCart(userId, sessionToken));
    }

    @Transactional
    public CartResponse addItem(UUID userId, String sessionToken, AddCartItemRequest request) {
        Cart cart = resolveCart(userId, sessionToken);
        CartItem item = items.findByCartIdAndSku(cart.getId(), request.sku())
                .orElseGet(() -> {
                    CartItem created = new CartItem();
                    created.setCart(cart);
                    created.setSku(request.sku());
                    created.setUnitPriceAmount(request.unitPriceAmount());
                    created.setUnitPriceCurrency(
                            request.unitPriceCurrency() == null || request.unitPriceCurrency().isBlank()
                                    ? "IRR"
                                    : request.unitPriceCurrency().toUpperCase());
                    created.setQuantity(0);
                    return created;
                });
        item.setQuantity(item.getQuantity() + request.quantity());
        items.save(item);
        reserve(item, request.quantity());
        notifyLowStock(userId, item);
        return toResponse(cart);
    }

    @Transactional
    public CartResponse updateItem(UUID userId, String sessionToken, UUID itemId, int quantity) {
        Cart cart = resolveCart(userId, sessionToken);
        CartItem item = items.findByIdAndCartId(itemId, cart.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        int delta = quantity - item.getQuantity();
        item.setQuantity(quantity);
        items.save(item);
        if (delta > 0) {
            reserve(item, delta);
        } else if (delta < 0) {
            refreshReservation(item);
        }
        return toResponse(cart);
    }

    @Transactional
    public CartResponse removeItem(UUID userId, String sessionToken, UUID itemId) {
        Cart cart = resolveCart(userId, sessionToken);
        CartItem item = items.findByIdAndCartId(itemId, cart.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        inventory.releaseByReference(item.getId());
        items.delete(item);
        return toResponse(cart);
    }

    @Transactional
    public void clear(UUID userId, String sessionToken) {
        Cart cart = resolveCart(userId, sessionToken);
        List<CartItem> cartItems = items.findByCartIdOrderByCreatedAtAsc(cart.getId());
        cartItems.forEach(item -> inventory.releaseByReference(item.getId()));
        items.deleteAll(cartItems);
    }

    private void reserve(CartItem item, int quantity) {
        if (quantity <= 0 || item.getSku() == null) {
            return;
        }
        if (!inventory.isTracked(item.getSku())) {
            return;
        }
        inventory.reserve(item.getSku(), quantity, item.getId());
    }

    private void notifyLowStock(UUID userId, CartItem item) {
        if (userId == null || item.getSku() == null || !inventory.isTracked(item.getSku())) {
            return;
        }
        int available = inventory.available(item.getSku());
        if (available > lowStockNotifyThreshold) {
            return;
        }
        String message = available > 0
                ? Messages.get("cart.lowstock.low", available, item.getSku())
                : Messages.get("cart.lowstock.empty", item.getSku());
        telegramPort.sendToUser(userId, message);
    }

    private void refreshReservation(CartItem item) {
        if (item.getSku() == null || !inventory.isTracked(item.getSku())) {
            return;
        }
        inventory.releaseByReference(item.getId());
        if (item.getQuantity() > 0) {
            inventory.reserve(item.getSku(), item.getQuantity(), item.getId());
        }
    }

    private Cart resolveCart(UUID userId, String sessionToken) {
        if (userId != null) {
            return carts.findByUserRefIdAndStatusAndDeletedAtIsNull(userId, ACTIVE)
                    .orElseGet(() -> createCart(userId, null));
        }
        if (sessionToken == null || sessionToken.isBlank()) {
            throw new ResourceNotFoundException("Cart not found for session");
        }
        return carts.findBySessionTokenAndStatusAndDeletedAtIsNull(sessionToken, ACTIVE)
                .orElseGet(() -> createCart(null, sessionToken));
    }

    private Cart createCart(UUID userId, String sessionToken) {
        Cart cart = new Cart();
        cart.setUserRefId(userId);
        cart.setSessionToken(sessionToken);
        cart.setStatus(ACTIVE);
        return carts.save(cart);
    }

    private CartResponse toResponse(Cart cart) {
        List<CartItem> cartItems = items.findByCartIdOrderByCreatedAtAsc(cart.getId());
        List<CartItemResponse> responses = cartItems.stream()
                .map(item -> new CartItemResponse(
                        item.getId(),
                        item.getSku(),
                        item.getQuantity(),
                        item.getUnitPriceAmount(),
                        item.getUnitPriceCurrency(),
                        item.getUnitPriceAmount().multiply(BigDecimal.valueOf(item.getQuantity()))))
                .toList();
        BigDecimal total = responses.stream()
                .map(CartItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        String currency = responses.stream()
                .map(CartItemResponse::currency)
                .findFirst()
                .orElse("IRR");
        int itemCount = responses.stream().mapToInt(CartItemResponse::quantity).sum();
        return new CartResponse(cart.getId(), cart.getStatus(), responses, itemCount, total, currency);
    }
}
