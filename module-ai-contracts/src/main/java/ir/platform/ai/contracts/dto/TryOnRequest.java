package ir.platform.ai.contracts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TryOnRequest(
        @NotBlank @Size(max = 500) String userPhotoUrl,
        @NotBlank @Size(max = 500) String productImageUrl,
        @Size(max = 200) String productTitle,
        @Size(max = 200) String gender,
        @Size(max = 200) String note
) {
}
