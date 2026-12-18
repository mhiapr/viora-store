package ir.platform.inventory.contracts.dto;

import jakarta.validation.constraints.NotNull;

public record AdjustStockRequest(
        @NotNull Integer quantityDelta
) {
}
