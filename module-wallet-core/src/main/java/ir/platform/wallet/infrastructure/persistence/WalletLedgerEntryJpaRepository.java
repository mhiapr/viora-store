package ir.platform.wallet.infrastructure.persistence;

import ir.platform.wallet.domain.model.WalletLedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WalletLedgerEntryJpaRepository extends JpaRepository<WalletLedgerEntry, UUID> {

    List<WalletLedgerEntry> findByWalletAccountIdOrderByCreatedAtDesc(UUID walletAccountId);
}
