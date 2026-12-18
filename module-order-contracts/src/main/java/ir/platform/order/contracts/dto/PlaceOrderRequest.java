package ir.platform.order.contracts.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.Map;

public record PlaceOrderRequest(
        @NotBlank String idempotencyKey,
        Map<String, String> shippingAddress,
        @NotEmpty List<@Valid PlaceOrderItemRequest> items
) {
}
