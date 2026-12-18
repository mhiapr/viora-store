package ir.platform.ai.contracts.dto;

public record ProductSearchRequest(
        String query,
        String gender
) {
}