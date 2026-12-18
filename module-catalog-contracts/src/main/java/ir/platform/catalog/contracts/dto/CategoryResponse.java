package ir.platform.catalog.contracts.dto;

import java.util.UUID;

public record CategoryResponse(
        UUID id,
        UUID parentId,
        String name,
        String slug,
        int displayOrder,
        boolean active
) {
}
