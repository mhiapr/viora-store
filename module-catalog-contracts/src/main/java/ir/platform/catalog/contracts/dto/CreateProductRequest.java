package ir.platform.catalog.contracts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateProductRequest(
        @NotNull UUID categoryId,
        UUID brandId,
        UUID vendorRefId,
        @NotBlank @Size(max = 300) String title,
        @NotBlank @Size(max = 350) String slug,
        String description,
        String status
) {
}
