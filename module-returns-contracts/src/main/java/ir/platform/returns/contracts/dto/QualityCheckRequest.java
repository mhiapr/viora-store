package ir.platform.returns.contracts.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record QualityCheckRequest(
        @NotEmpty List<@Valid QualityCheckItemRequest> items
) {
}
