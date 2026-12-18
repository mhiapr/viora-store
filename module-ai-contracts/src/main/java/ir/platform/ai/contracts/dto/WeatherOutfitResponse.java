package ir.platform.ai.contracts.dto;

import java.util.List;

public record WeatherOutfitResponse(
        String summary,
        List<StyleSetItem> items
) {
}
