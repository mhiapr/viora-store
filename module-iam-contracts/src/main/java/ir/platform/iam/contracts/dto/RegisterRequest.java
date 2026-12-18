package ir.platform.iam.contracts.dto;

import ir.platform.shared.kernel.validation.ValidPhoneNumber;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @ValidPhoneNumber String phoneNumber,
        @Email String email,
        @NotBlank @Size(min = 8, max = 100) String password,
        String userType,
        @Size(max = 150) String displayName
) {
}
