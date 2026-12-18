package ir.platform.payment.infrastructure.persistence;

import ir.platform.payment.domain.model.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PaymentTransactionJpaRepository extends JpaRepository<PaymentTransaction, UUID> {

    List<PaymentTransaction> findByOrderRefIdOrderByCreatedAtDesc(UUID orderRefId);
}
