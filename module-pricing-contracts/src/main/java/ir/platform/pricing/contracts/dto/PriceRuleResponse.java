package ir.platform.pricing.contracts.dto;

import java.util.List;
import java.util.UUID;

public record PriceRuleResponse(
        UUID id,
        String ruleType,
        UUID categoryRefId,
        UUID productRefId,
        boolean active,
        List<TierResponse> tiers
) {
}
