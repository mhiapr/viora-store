package ir.platform.ai.contracts.dto;

import java.util.List;

public record OutfitResponse(List<OutfitItem> items, String rationale) {
}
