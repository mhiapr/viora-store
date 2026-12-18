package ir.platform.vendor.contracts.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateVendorStatusRequest(
        @NotBlank String status
) {
}
