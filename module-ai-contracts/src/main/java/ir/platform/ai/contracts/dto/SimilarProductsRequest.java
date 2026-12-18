package ir.platform.ai.contracts.dto;

import java.util.List;

public record SimilarProductsRequest(
        String sku,
        String title,
        String category,
        List<CandidateProduct> candidates
) {
}
