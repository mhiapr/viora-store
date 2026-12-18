package ir.platform.ai.contracts.dto;

import java.util.List;

public record SimilarProductsResponse(
        List<String> similarSkus,
        List<String> complementarySkus,
        String rationale
) {
}
