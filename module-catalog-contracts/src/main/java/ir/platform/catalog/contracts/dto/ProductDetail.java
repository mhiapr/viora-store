package ir.platform.catalog.contracts.dto;

import java.util.List;
import java.util.UUID;

public record ProductDetail(
        UUID id,
        String title,
        String slug,
        String description,
        String status,
        CategoryResponse category,
        BrandResponse brand,
        List<String> images,
        List<VariantResponse> variants
) {
}
