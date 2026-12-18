package ir.platform.cart.contracts.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemResponse(
        UUID id,
        String sku,
        int quantity,
        BigDecimal unitPriceAmount,
        String currency,
        BigDecimal lineTotal
) {
}
