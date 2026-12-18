package ir.platform.vendor.contracts.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PayoutResponse(
        UUID id,
        UUID vendorId,
        BigDecimal amount,
        String currency,
        String status,
        OffsetDateTime scheduledAt,
        OffsetDateTime completedAt
) {
}
