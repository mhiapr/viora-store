package ir.platform.vendor.contracts.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record CreatePayoutRequest(
        @NotNull @Positive BigDecimal amount,
        String currency,
        @NotNull OffsetDateTime scheduledAt
) {
}
