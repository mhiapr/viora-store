package ir.platform.vendor.infrastructure.persistence;

import ir.platform.vendor.domain.model.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VendorJpaRepository extends JpaRepository<Vendor, UUID> {

    List<Vendor> findAllByDeletedAtIsNullOrderByBusinessNameAsc();

    Optional<Vendor> findByIdAndDeletedAtIsNull(UUID id);

    Optional<Vendor> findByOwnerUserRefIdAndDeletedAtIsNull(UUID ownerUserRefId);

    boolean existsByNationalIdAndDeletedAtIsNull(String nationalId);
}
