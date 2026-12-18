package ir.platform.ai.contracts.dto;

import java.util.List;

public record ChatRequest(
        String question,
        String productTitle,
        String productDescription,
        List<String> history
) {
}
