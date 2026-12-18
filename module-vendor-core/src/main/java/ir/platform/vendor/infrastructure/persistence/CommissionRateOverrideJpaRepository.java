package ir.platform.vendor.infrastructure.persistence;

import ir.platform.vendor.domain.model.CommissionRateOverride;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CommissionRateOverrideJpaRepository extends JpaRepository<CommissionRateOverride, UUID> {

    Optional<CommissionRateOverride> findByVendorIdAndCategoryRefIdAndDeletedAtIsNull(UUID vendorId, UUID categoryRefId);

    List<CommissionRateOverride> findByVendorIdAndDeletedAtIsNullOrderByCategoryRefIdAsc(UUID vendorId);
}
