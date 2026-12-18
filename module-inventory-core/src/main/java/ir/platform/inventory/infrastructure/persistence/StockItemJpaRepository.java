package ir.platform.inventory.infrastructure.persistence;

import ir.platform.inventory.domain.model.StockItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockItemJpaRepository extends JpaRepository<StockItem, UUID> {

    List<StockItem> findAllByDeletedAtIsNullOrderBySkuAsc();

    List<StockItem> findByWarehouseIdAndDeletedAtIsNullOrderBySkuAsc(UUID warehouseId);

    List<StockItem> findBySkuAndDeletedAtIsNull(String sku);

    Optional<StockItem> findByIdAndDeletedAtIsNull(UUID id);

    Optional<StockItem> findByWarehouseIdAndSkuAndDeletedAtIsNull(UUID warehouseId, String sku);
}
