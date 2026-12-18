package ir.platform.returns.contracts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record QualityCheckItemRequest(
        @NotNull UUID returnItemId,
        @NotBlank String result
) {
}
