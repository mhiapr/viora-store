package ir.platform.iam.contracts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UploadPhotoRequest(
        @NotBlank @Size(max = 500) String url
) {
}
