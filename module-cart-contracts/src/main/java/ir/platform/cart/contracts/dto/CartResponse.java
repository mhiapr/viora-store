package ir.platform.cart.contracts.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CartResponse(
        UUID id,
        String status,
        List<CartItemResponse> items,
        int itemCount,
        BigDecimal totalAmount,
        String currency
) {
}
