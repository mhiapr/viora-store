package ir.platform.pricing.contracts.dto;

import java.math.BigDecimal;

public record TierDiscountResponse(
        int quantity,
        BigDecimal discountPercentage
) {
}
