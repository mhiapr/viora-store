package ir.platform.catalog.contracts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateBrandRequest(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 200) String slug,
        @Size(max = 500) String logoUrl
) {
}
