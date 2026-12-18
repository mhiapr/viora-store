package ir.platform.ai.contracts.dto;

import java.util.List;

public record RecommendResponse(List<String> suggestions, String rationale) {
}
