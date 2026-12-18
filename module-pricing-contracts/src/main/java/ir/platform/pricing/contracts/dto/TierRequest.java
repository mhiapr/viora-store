package ir.platform.pricing.contracts.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TierRequest(
        @NotNull @Positive Integer minQuantity,
        @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal discountPercentage
) {
}
