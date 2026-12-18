package ir.platform.catalog.contracts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddImageRequest(
        @NotBlank @Size(max = 500) String url,
        int displayOrder,
        boolean primary
) {
}
