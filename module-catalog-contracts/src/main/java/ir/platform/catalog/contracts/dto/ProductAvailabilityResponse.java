package ir.platform.catalog.contracts.dto;

import java.util.List;

public record ProductAvailabilityResponse(
        String slug,
        List<VariantAvailability> variants
) {

    public record VariantAvailability(
            String sku,
            int availableQuantity,
            boolean tracked,
            boolean lowStock
    ) {
    }
}
