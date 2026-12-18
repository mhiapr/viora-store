package ir.platform.inventory.infrastructure.persistence;

import ir.platform.inventory.domain.model.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WarehouseJpaRepository extends JpaRepository<Warehouse, UUID> {

    List<Warehouse> findAllByDeletedAtIsNullOrderByNameAsc();

    Optional<Warehouse> findByIdAndDeletedAtIsNull(UUID id);

    boolean existsByNameAndDeletedAtIsNull(String name);
}
