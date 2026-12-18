package ir.platform.returns.contracts.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record ReturnItemRequest(
        @NotNull UUID orderItemRefId,
        @NotNull @Positive Integer quantity
) {
}
