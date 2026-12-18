package ir.platform.ai.contracts.dto;

import java.util.List;

public record OutfitRequest(
        String occasion,
        String gender,
        Long budgetToman,
        List<String> preferredColors
) {
}
