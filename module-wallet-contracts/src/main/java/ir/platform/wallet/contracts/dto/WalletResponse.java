package ir.platform.wallet.contracts.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record WalletResponse(
        UUID id,
        UUID userRefId,
        BigDecimal balanceAmount,
        String balanceCurrency
) {
}
