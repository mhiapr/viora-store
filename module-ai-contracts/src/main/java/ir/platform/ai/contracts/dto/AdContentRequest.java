package ir.platform.ai.contracts.dto;

public record AdContentRequest(
        String productTitle,
        String channel,
        String tone
) {
}
