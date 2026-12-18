package ir.platform.vendor.infrastructure.persistence;

import ir.platform.vendor.domain.model.VendorLedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VendorLedgerEntryJpaRepository extends JpaRepository<VendorLedgerEntry, UUID> {

    List<VendorLedgerEntry> findByVendorIdOrderByCreatedAtDesc(UUID vendorId);
}
