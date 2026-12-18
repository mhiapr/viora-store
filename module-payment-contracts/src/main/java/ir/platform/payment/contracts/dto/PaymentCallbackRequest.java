package ir.platform.payment.contracts.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record PaymentCallbackRequest(
        @NotNull UUID transactionId,
        boolean success,
        String gatewayReferenceId
) {
}
