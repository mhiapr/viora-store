package ir.platform.pricing.contracts.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

public record CreatePriceRuleRequest(
        UUID categoryRefId,
        UUID productRefId,
        @NotEmpty List<@Valid TierRequest> tiers
) {
}
