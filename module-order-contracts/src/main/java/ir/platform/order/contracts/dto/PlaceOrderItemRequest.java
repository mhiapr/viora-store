package ir.platform.order.contracts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.UUID;

public record PlaceOrderItemRequest(
        @NotBlank String sku,
        @NotBlank String productTitle,
        @NotNull @PositiveOrZero BigDecimal unitPriceAmount,
        String currency,
        @NotNull @Positive Integer quantity,
        UUID vendorRefId
) {
}
