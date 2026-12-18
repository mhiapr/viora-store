package ir.platform.wallet.contracts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record WalletOperationRequest(
        @NotNull @Positive BigDecimal amount,
        String currency,
        @NotBlank String referenceType,
        UUID referenceId
) {
}
