package ir.platform.wallet.contracts.port;

import java.math.BigDecimal;
import java.util.UUID;

public interface WalletPort {

    BigDecimal balance(UUID userRefId);

    void credit(UUID userRefId, BigDecimal amount, String referenceType, UUID referenceId);

    void debit(UUID userRefId, BigDecimal amount, String referenceType, UUID referenceId);
}
