package ir.platform.pricing.contracts.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CouponResponse(
        UUID id,
        String code,
        String discountType,
        BigDecimal discountValue,
        Integer usageLimitTotal,
        Integer usageLimitPerUser,
        OffsetDateTime validFrom,
        OffsetDateTime validUntil,
        boolean active
) {
}
