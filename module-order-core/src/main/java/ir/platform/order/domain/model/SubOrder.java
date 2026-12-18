package ir.platform.order.domain.model;

import ir.platform.shared.kernel.entity.BaseVersionedSoftDeletableAuditableEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "SUB_ORDER", schema = "ORDERS")
public class SubOrder extends BaseVersionedSoftDeletableAuditableEntity {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ORDER_ID", nullable = false)
    private OrderHeader order;

    @Column(name = "VENDOR_REF_ID")
    private UUID vendorRefId;

    @Enumerated(EnumType.STRING)
    @Column(name = "SUB_ORDER_STATUS", nullable = false, length = 30)
    private SubOrderStatus status;

    @Column(name = "TRACKING_CODE", length = 100)
    private String trackingCode;

    @Column(name = "SHIPPING_PROVIDER", length = 100)
    private String shippingProvider;

    @Column(name = "COMMISSION_RATE", nullable = false, precision = 5, scale = 2)
    private BigDecimal commissionRate;

    @Column(name = "COMMISSION_AMOUNT", nullable = false, precision = 19, scale = 0)
    private BigDecimal commissionAmount;

    @Column(name = "COMMISSION_CURRENCY", nullable = false, length = 3)
    private String commissionCurrency;

    @Column(name = "SUBTOTAL_AMOUNT", nullable = false, precision = 19, scale = 0)
    private BigDecimal subtotalAmount;

    @Column(name = "SUBTOTAL_CURRENCY", nullable = false, length = 3)
    private String subtotalCurrency;

    @OneToMany(mappedBy = "subOrder", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderItem> items = new ArrayList<>();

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

    public OrderHeader getOrder() {
        return order;
    }

    public void setOrder(OrderHeader order) {
        this.order = order;
    }

    public UUID getVendorRefId() {
        return vendorRefId;
    }

    public void setVendorRefId(UUID vendorRefId) {
        this.vendorRefId = vendorRefId;
    }

    public SubOrderStatus getStatus() {
        return status;
    }

    public void setStatus(SubOrderStatus status) {
        this.status = status;
    }

    public String getTrackingCode() {
        return trackingCode;
    }

    public void setTrackingCode(String trackingCode) {
        this.trackingCode = trackingCode;
    }

    public String getShippingProvider() {
        return shippingProvider;
    }

    public void setShippingProvider(String shippingProvider) {
        this.shippingProvider = shippingProvider;
    }

    public BigDecimal getCommissionRate() {
        return commissionRate;
    }

    public void setCommissionRate(BigDecimal commissionRate) {
        this.commissionRate = commissionRate;
    }

    public BigDecimal getCommissionAmount() {
        return commissionAmount;
    }

    public void setCommissionAmount(BigDecimal commissionAmount) {
        this.commissionAmount = commissionAmount;
    }

    public String getCommissionCurrency() {
        return commissionCurrency;
    }

    public void setCommissionCurrency(String commissionCurrency) {
        this.commissionCurrency = commissionCurrency;
    }

    public BigDecimal getSubtotalAmount() {
        return subtotalAmount;
    }

    public void setSubtotalAmount(BigDecimal subtotalAmount) {
        this.subtotalAmount = subtotalAmount;
    }

    public String getSubtotalCurrency() {
        return subtotalCurrency;
    }

    public void setSubtotalCurrency(String subtotalCurrency) {
        this.subtotalCurrency = subtotalCurrency;
    }

    public List<OrderItem> getItems() {
        return items;
    }
}
