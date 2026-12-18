package ir.platform.pricing.domain.model;

import ir.platform.shared.kernel.entity.BaseAppendOnlyEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "COUPON_USAGE", schema = "PRICING")
public class CouponUsage extends BaseAppendOnlyEntity {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "COUPON_ID", nullable = false)
    private Coupon coupon;

    @Column(name = "USER_REF_ID", nullable = false, updatable = false)
    private UUID userRefId;

    @Column(name = "ORDER_REF_ID", nullable = false, updatable = false)
    private UUID orderRefId;

    @Column(name = "USED_AT", nullable = false, updatable = false)
    private OffsetDateTime usedAt;

    @PrePersist
    void initialize() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (usedAt == null) {
            usedAt = OffsetDateTime.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public Coupon getCoupon() {
        return coupon;
    }

    public void setCoupon(Coupon coupon) {
        this.coupon = coupon;
    }

    public UUID getUserRefId() {
        return userRefId;
    }

    public void setUserRefId(UUID userRefId) {
        this.userRefId = userRefId;
    }

    public UUID getOrderRefId() {
        return orderRefId;
    }

    public void setOrderRefId(UUID orderRefId) {
        this.orderRefId = orderRefId;
    }

    public OffsetDateTime getUsedAt() {
        return usedAt;
    }
}
