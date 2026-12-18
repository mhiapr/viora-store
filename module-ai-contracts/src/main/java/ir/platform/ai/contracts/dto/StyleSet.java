package ir.platform.ai.contracts.dto;

import java.util.List;

public record StyleSet(
        String name,
        String description,
        List<StyleSetItem> items
) {
}
