package ir.platform.admin.contracts.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AdminOrderSummary(
        UUID id,
        UUID userRefId,
        String status,
        BigDecimal totalAmount,
        String currency,
        OffsetDateTime createdAt
) {
}
