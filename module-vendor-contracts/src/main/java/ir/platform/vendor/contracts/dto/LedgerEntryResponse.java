package ir.platform.vendor.contracts.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record LedgerEntryResponse(
        UUID id,
        UUID vendorId,
        UUID subOrderRefId,
        String entryType,
        BigDecimal amount,
        String currency,
        BigDecimal balanceAfter,
        OffsetDateTime createdAt
) {
}
