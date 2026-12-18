package ir.platform.order.contracts.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(
        UUID id,
        String sku,
        String productTitle,
        BigDecimal unitPriceAmount,
        String currency,
        int quantity,
        BigDecimal lineTotal
) {
}
