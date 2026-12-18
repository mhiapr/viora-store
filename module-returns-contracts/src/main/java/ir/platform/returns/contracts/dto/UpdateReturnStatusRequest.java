package ir.platform.returns.contracts.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateReturnStatusRequest(
        @NotBlank String status
) {
}
