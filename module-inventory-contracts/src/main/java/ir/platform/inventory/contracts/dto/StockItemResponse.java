package ir.platform.inventory.contracts.dto;

import java.util.UUID;

public record StockItemResponse(
        UUID id,
        UUID warehouseId,
        String sku,
        int quantityOnHand,
        int quantityReserved,
        int availableQuantity,
        int lowStockThreshold,
        boolean lowStock
) {
}
