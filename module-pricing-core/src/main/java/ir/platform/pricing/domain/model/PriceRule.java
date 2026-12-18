package ir.platform.pricing.domain.model;

import ir.platform.shared.kernel.entity.BaseSoftDeletableAuditableEntity;
import ir.platform.shared.kernel.entity.BooleanNumericConverter;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "PRICE_RULE", schema = "PRICING")
public class PriceRule extends BaseSoftDeletableAuditableEntity {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "RULE_TYPE", nullable = false, length = 30)
    private String ruleType;

    @Column(name = "CATEGORY_REF_ID")
    private UUID categoryRefId;

    @Column(name = "PRODUCT_REF_ID")
    private UUID productRefId;

    @Convert(converter = BooleanNumericConverter.class)
    @Column(name = "IS_ACTIVE", nullable = false)
    private boolean active;

    @OneToMany(mappedBy = "priceRule", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<PricingTier> tiers = new ArrayList<>();

    @PrePersist
    void initialize() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (ruleType == null) {
            ruleType = "TIERED_B2B";
        }
    }

    public UUID getId() {
        return id;
    }

    public String getRuleType() {
        return ruleType;
    }

    public UUID getCategoryRefId() {
        return categoryRefId;
    }

    public void setCategoryRefId(UUID categoryRefId) {
        this.categoryRefId = categoryRefId;
    }

    public UUID getProductRefId() {
        return productRefId;
    }

    public void setProductRefId(UUID productRefId) {
        this.productRefId = productRefId;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<PricingTier> getTiers() {
        return tiers;
    }
}
