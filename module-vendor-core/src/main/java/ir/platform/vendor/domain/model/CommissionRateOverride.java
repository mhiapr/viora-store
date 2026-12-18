package ir.platform.vendor.domain.model;

import ir.platform.shared.kernel.entity.BaseSoftDeletableAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "VENDOR_COMMISSION_RATE_OVERRIDE", schema = "VENDOR")
public class CommissionRateOverride extends BaseSoftDeletableAuditableEntity {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "VENDOR_ID", nullable = false)
    private Vendor vendor;

    @Column(name = "CATEGORY_REF_ID", nullable = false)
    private UUID categoryRefId;

    @Column(name = "RATE", nullable = false, precision = 5, scale = 2)
    private BigDecimal rate;

    @PrePersist
    void assignId() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }

    public UUID getId() {
        return id;
    }

    public Vendor getVendor() {
        return vendor;
    }

    public void setVendor(Vendor vendor) {
        this.vendor = vendor;
    }

    public UUID getCategoryRefId() {
        return categoryRefId;
    }

    public void setCategoryRefId(UUID categoryRefId) {
        this.categoryRefId = categoryRefId;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }
}
