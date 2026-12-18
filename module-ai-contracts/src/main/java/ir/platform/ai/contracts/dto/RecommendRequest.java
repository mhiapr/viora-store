package ir.platform.ai.contracts.dto;

import java.util.List;

public record RecommendRequest(List<String> viewedSkus, String category) {
}
