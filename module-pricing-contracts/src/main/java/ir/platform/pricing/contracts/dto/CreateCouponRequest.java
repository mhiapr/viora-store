package ir.platform.pricing.contracts.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record CreateCouponRequest(
        @NotBlank @Size(max = 50) String code,
        @NotBlank String discountType,
        @NotNull @DecimalMin("0.00") BigDecimal discountValue,
        @Positive Integer usageLimitTotal,
        @Positive Integer usageLimitPerUser,
        @NotNull OffsetDateTime validFrom,
        @NotNull OffsetDateTime validUntil
) {
}
