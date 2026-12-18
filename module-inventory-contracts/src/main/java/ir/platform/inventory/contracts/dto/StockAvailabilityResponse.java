package ir.platform.inventory.contracts.dto;

public record StockAvailabilityResponse(
        String sku,
        int availableQuantity
) {
}
