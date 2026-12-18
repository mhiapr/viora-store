package ir.platform.payment.contracts.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record InitiatePaymentRequest(
        @NotNull UUID orderRefId,
        @NotNull @Positive BigDecimal amount,
        String currency,
        String gatewayType
) {
}
