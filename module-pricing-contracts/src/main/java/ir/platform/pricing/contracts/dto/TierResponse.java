package ir.platform.pricing.contracts.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record TierResponse(
        UUID id,
        int minQuantity,
        BigDecimal discountPercentage
) {
}
