package ir.platform.inventory.contracts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record ReserveStockRequest(
        @NotBlank @Size(max = 64) String sku,
        @NotNull @Positive Integer quantity,
        UUID cartItemRefId,
        Integer ttlMinutes
) {
}
