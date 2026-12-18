package ir.platform.ai.contracts.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Map;

public record GenerateDescriptionRequest(
        @NotBlank String productTitle,
        Map<String, String> attributes,
        String tone
) {
}
