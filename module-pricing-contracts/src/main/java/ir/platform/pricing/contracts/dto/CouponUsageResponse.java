package ir.platform.pricing.contracts.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CouponUsageResponse(
        UUID id,
        UUID couponId,
        String code,
        UUID userRefId,
        UUID orderRefId,
        OffsetDateTime usedAt
) {
}
