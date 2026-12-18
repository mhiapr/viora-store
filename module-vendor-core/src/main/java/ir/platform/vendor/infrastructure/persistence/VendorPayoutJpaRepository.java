package ir.platform.vendor.infrastructure.persistence;

import ir.platform.vendor.domain.model.VendorPayout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VendorPayoutJpaRepository extends JpaRepository<VendorPayout, UUID> {

    List<VendorPayout> findByVendorIdOrderByScheduledAtDesc(UUID vendorId);

    Optional<VendorPayout> findByIdAndVendorId(UUID id, UUID vendorId);
}
