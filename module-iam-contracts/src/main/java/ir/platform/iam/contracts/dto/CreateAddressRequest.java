package ir.platform.iam.contracts.dto;

import ir.platform.shared.kernel.validation.ValidPhoneNumber;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAddressRequest(
        @NotBlank @Size(max = 150) String recipientName,
        @NotBlank @ValidPhoneNumber String recipientPhone,
        @NotBlank @Size(max = 100) String province,
        @NotBlank @Size(max = 100) String city,
        @NotBlank @Size(max = 10) String postalCode,
        @NotBlank @Size(max = 500) String fullAddress,
        boolean defaultAddress
) {
}
