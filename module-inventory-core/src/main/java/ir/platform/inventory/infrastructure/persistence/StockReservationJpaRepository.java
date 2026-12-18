package ir.platform.inventory.infrastructure.persistence;

import ir.platform.inventory.domain.model.ReservationStatus;
import ir.platform.inventory.domain.model.StockReservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface StockReservationJpaRepository extends JpaRepository<StockReservation, UUID> {

    List<StockReservation> findByCartItemRefIdOrderByCreatedAtDesc(UUID cartItemRefId);

    List<StockReservation> findByStatusAndExpiresAtBefore(ReservationStatus status, OffsetDateTime moment);
}
