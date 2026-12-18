package ir.platform.ai.contracts.dto;

import ir.platform.catalog.contracts.dto.ProductSummary;

import java.util.List;

public record ProductSearchResponse(
        List<ProductSummary> items,
        String rationale
) {
}