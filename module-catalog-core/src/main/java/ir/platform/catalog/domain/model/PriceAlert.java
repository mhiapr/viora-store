package ir.platform.catalog.domain.model;

import ir.platform.shared.kernel.entity.BaseSoftDeletableAuditableEntity;
import ir.platform.shared.kernel.entity.BooleanNumericConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "PRICE_ALERT", schema = "CATALOG")
public class PriceAlert extends BaseSoftDeletableAuditableEntity {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "USER_REF_ID", nullable = false)
    private UUID userRefId;

    @Column(name = "SKU", nullable = false, length = 64)
    private String sku;

    @Column(name = "TARGET_PRICE", nullable = false)
    private BigDecimal targetPrice;

    @Column(name = "CURRENCY", nullable = false, length = 3)
    private String currency;

    @Convert(converter = BooleanNumericConverter.class)
    @Column(name = "NOTIFIED", nullable = false)
    private boolean notified;

    @PrePersist
    void assignId() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserRefId() {
        return userRefId;
    }

    public void setUserRefId(UUID userRefId) {
        this.userRefId = userRefId;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public BigDecimal getTargetPrice() {
        return targetPrice;
    }

    public void setTargetPrice(BigDecimal targetPrice) {
        this.targetPrice = targetPrice;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public boolean isNotified() {
        return notified;
    }

    public void setNotified(boolean notified) {
        this.notified = notified;
    }
}
