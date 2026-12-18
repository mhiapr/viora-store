package ir.platform.ai.contracts.dto;

public record TryOnResponse(
        String imageUrl,
        boolean generated,
        String provider,
        String message
) {
}
