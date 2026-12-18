package ir.platform.iam.contracts.dto;

import ir.platform.shared.kernel.validation.ValidPhoneNumber;
import jakarta.validation.constraints.NotBlank;

public record OtpVerifyRequest(
        @NotBlank @ValidPhoneNumber String phoneNumber,
        @NotBlank String code
) {
}
