package ir.platform.catalog.contracts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateCategoryRequest(
        UUID parentId,
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 200) String slug,
        int displayOrder
) {
}
