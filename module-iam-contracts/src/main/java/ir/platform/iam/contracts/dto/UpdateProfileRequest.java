package ir.platform.iam.contracts.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Email String email,
        @Size(max = 150) String displayName,
        @Size(max = 500) String avatarUrl
) {
}
