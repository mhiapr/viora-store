package ir.platform.order.domain.model;

import ir.platform.shared.kernel.entity.BaseVersionedAuditableEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "ORDER_HEADER", schema = "ORDERS")
public class OrderHeader extends BaseVersionedAuditableEntity {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "USER_REF_ID", nullable = false)
    private UUID userRefId;

    @Column(name = "IDEMPOTENCY_KEY", nullable = false, length = 100)
    private String idempotencyKey;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "SHIPPING_ADDRESS_SNAPSHOT", nullable = false)
    private Map<String, String> shippingAddressSnapshot = new HashMap<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "ORDER_STATUS", nullable = false, length = 30)
    private OrderStatus orderStatus;

    @Column(name = "TOTAL_AMOUNT", nullable = false, precision = 19, scale = 0)
    private BigDecimal totalAmount;

    @Column(name = "TOTAL_CURRENCY", nullable = false, length = 3)
    private String totalCurrency;

    @Column(name = "COUPON_REF_ID")
    private UUID couponRefId;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SubOrder> subOrders = new ArrayList<>();

    @PrePersist
    void assignId() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserRefId() {
        return userRefId;
    }

    public void setUserRefId(UUID userRefId) {
        this.userRefId = userRefId;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public Map<String, String> getShippingAddressSnapshot() {
        return shippingAddressSnapshot;
    }

    public void setShippingAddressSnapshot(Map<String, String> shippingAddressSnapshot) {
        this.shippingAddressSnapshot = shippingAddressSnapshot;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getTotalCurrency() {
        return totalCurrency;
    }

    public void setTotalCurrency(String totalCurrency) {
        this.totalCurrency = totalCurrency;
    }

    public UUID getCouponRefId() {
        return couponRefId;
    }

    public void setCouponRefId(UUID couponRefId) {
        this.couponRefId = couponRefId;
    }

    public List<SubOrder> getSubOrders() {
        return subOrders;
    }
}
