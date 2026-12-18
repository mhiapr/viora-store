package ir.platform.inventory.contracts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateStockItemRequest(
        @NotNull UUID warehouseId,
        @NotBlank @Size(max = 64) String sku,
        @NotNull @PositiveOrZero Integer quantityOnHand,
        @PositiveOrZero Integer lowStockThreshold
) {
}
