package ir.platform.returns.contracts.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CreateReturnRequest(
        @NotNull UUID orderRefId,
        @NotNull UUID subOrderRefId,
        @NotBlank @Size(max = 500) String reason,
        @NotEmpty List<@Valid ReturnItemRequest> items
) {
}
