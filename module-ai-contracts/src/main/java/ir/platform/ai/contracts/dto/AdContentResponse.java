package ir.platform.ai.contracts.dto;

import java.util.List;

public record AdContentResponse(String headline, String body, List<String> hashtags) {
}
