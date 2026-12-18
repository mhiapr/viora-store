package ir.platform.catalog.contracts.dto;

import java.util.UUID;

public record BrandResponse(
        UUID id,
        String name,
        String slug,
        String logoUrl,
        boolean active
) {
}
