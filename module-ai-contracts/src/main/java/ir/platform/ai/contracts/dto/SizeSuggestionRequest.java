package ir.platform.ai.contracts.dto;

public record SizeSuggestionRequest(
        Double heightCm,
        Double weightKg,
        Double chestCm,
        Double waistCm,
        String brand
) {
}
