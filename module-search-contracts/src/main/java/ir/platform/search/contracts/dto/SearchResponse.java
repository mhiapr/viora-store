package ir.platform.search.contracts.dto;

import ir.platform.catalog.contracts.dto.ProductSummary;

import java.util.List;

public record SearchResponse(
        List<ProductSummary> items,
        int page,
        int size,
        long total
) {
}
