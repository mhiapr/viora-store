package ir.platform.catalog.infrastructure.persistence;

import ir.platform.catalog.domain.model.PriceAlert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PriceAlertJpaRepository extends JpaRepository<PriceAlert, UUID> {

    List<PriceAlert> findByUserRefIdAndDeletedAtIsNullOrderByCreatedAtDesc(UUID userRefId);

    Optional<PriceAlert> findByIdAndDeletedAtIsNull(UUID id);
}
