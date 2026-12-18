package ir.platform.vendor.domain.model;

import ir.platform.shared.kernel.entity.BaseVersionedSoftDeletableAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "VENDOR_VENDOR", schema = "VENDOR")
public class Vendor extends BaseVersionedSoftDeletableAuditableEntity {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "OWNER_USER_REF_ID")
    private UUID ownerUserRefId;

    @Column(name = "BUSINESS_NAME", nullable = false, length = 300)
    private String businessName;

    @Column(name = "NATIONAL_ID", nullable = false, length = 50)
    private String nationalId;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 20)
    private VendorStatus status;

    @Column(name = "DEFAULT_COMMISSION_RATE", nullable = false, precision = 5, scale = 2)
    private BigDecimal defaultCommissionRate;

    @PrePersist
    void initialize() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (status == null) {
            status = VendorStatus.PENDING_REVIEW;
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerUserRefId() {
        return ownerUserRefId;
    }

    public void setOwnerUserRefId(UUID ownerUserRefId) {
        this.ownerUserRefId = ownerUserRefId;
    }

    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public String getNationalId() {
        return nationalId;
    }

    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }

    public VendorStatus getStatus() {
        return status;
    }

    public void setStatus(VendorStatus status) {
        this.status = status;
    }

    public BigDecimal getDefaultCommissionRate() {
        return defaultCommissionRate;
    }

    public void setDefaultCommissionRate(BigDecimal defaultCommissionRate) {
        this.defaultCommissionRate = defaultCommissionRate;
    }
}
