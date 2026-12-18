package ir.platform.ai.contracts.dto;

public record AiStatusResponse(
        boolean llmConfigured,
        boolean imageConfigured,
        boolean localModelConfigured,
        boolean rerankConfigured,
        String model,
        String rerankModel,
        String mode
) {
}
