package ir.platform.catalog.contracts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreatePriceAlertRequest(
        @NotBlank String sku,
        @NotNull @Positive BigDecimal targetPrice,
        String currency
) {
}
