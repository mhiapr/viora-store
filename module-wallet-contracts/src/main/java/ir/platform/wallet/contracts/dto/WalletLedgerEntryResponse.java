package ir.platform.wallet.contracts.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record WalletLedgerEntryResponse(
        UUID id,
        String entryType,
        BigDecimal amount,
        String currency,
        BigDecimal balanceAfter,
        String referenceType,
        UUID referenceId,
        OffsetDateTime createdAt
) {
}
