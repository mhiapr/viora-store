package ir.platform.cart.contracts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record AddCartItemRequest(
        @NotBlank String sku,
        @NotNull @Positive Integer quantity,
        @NotNull @PositiveOrZero BigDecimal unitPriceAmount,
        String unitPriceCurrency
) {
}
