package ir.platform.wallet.infrastructure.persistence;

import ir.platform.wallet.domain.model.WalletAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface WalletAccountJpaRepository extends JpaRepository<WalletAccount, UUID> {

    Optional<WalletAccount> findByUserRefIdAndDeletedAtIsNull(UUID userRefId);
}
