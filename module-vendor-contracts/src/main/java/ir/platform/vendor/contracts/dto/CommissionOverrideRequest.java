package ir.platform.vendor.contracts.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CommissionOverrideRequest(
        @NotNull UUID categoryRefId,
        @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal rate
) {
}
