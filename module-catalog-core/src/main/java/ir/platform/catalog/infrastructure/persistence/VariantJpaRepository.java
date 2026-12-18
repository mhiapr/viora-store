package ir.platform.catalog.infrastructure.persistence;

import ir.platform.catalog.domain.model.Variant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VariantJpaRepository extends JpaRepository<Variant, UUID> {

    List<Variant> findByProductIdAndDeletedAtIsNull(UUID productId);

    Optional<Variant> findFirstBySkuAndDeletedAtIsNull(String sku);
}
