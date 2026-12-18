package ir.platform.catalog.contracts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Map;

public record CreateVariantRequest(
        @NotBlank @Size(max = 64) String sku,
        Map<String, String> attributes,
        @NotNull @PositiveOrZero BigDecimal basePriceAmount,
        String basePriceCurrency
) {
}
