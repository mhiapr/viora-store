package ir.platform.order.domain.model;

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
@Table(name = "ORDER_ITEM", schema = "ORDERS")
public class OrderItem {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SUB_ORDER_ID", nullable = false)
    private SubOrder subOrder;

    @Column(name = "SKU_SNAPSHOT", nullable = false, length = 64)
    private String skuSnapshot;

    @Column(name = "PRODUCT_TITLE_SNAPSHOT", nullable = false, length = 300)
    private String productTitleSnapshot;

    @Column(name = "UNIT_PRICE_SNAPSHOT_AMOUNT", nullable = false, precision = 19, scale = 0)
    private BigDecimal unitPriceAmount;

    @Column(name = "UNIT_PRICE_SNAPSHOT_CURRENCY", nullable = false, length = 3)
    private String unitPriceCurrency;

    @Column(name = "QUANTITY", nullable = false)
    private int quantity;

    @Column(name = "LINE_TOTAL_AMOUNT", nullable = false, precision = 19, scale = 0)
    private BigDecimal lineTotalAmount;

    @Column(name = "LINE_TOTAL_CURRENCY", nullable = false, length = 3)
    private String lineTotalCurrency;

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

    public SubOrder getSubOrder() {
        return subOrder;
    }

    public void setSubOrder(SubOrder subOrder) {
        this.subOrder = subOrder;
    }

    public String getSkuSnapshot() {
        return skuSnapshot;
    }

    public void setSkuSnapshot(String skuSnapshot) {
        this.skuSnapshot = skuSnapshot;
    }

    public String getProductTitleSnapshot() {
        return productTitleSnapshot;
    }

    public void setProductTitleSnapshot(String productTitleSnapshot) {
        this.productTitleSnapshot = productTitleSnapshot;
    }

    public BigDecimal getUnitPriceAmount() {
        return unitPriceAmount;
    }

    public void setUnitPriceAmount(BigDecimal unitPriceAmount) {
        this.unitPriceAmount = unitPriceAmount;
    }

    public String getUnitPriceCurrency() {
        return unitPriceCurrency;
    }

    public void setUnitPriceCurrency(String unitPriceCurrency) {
        this.unitPriceCurrency = unitPriceCurrency;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getLineTotalAmount() {
        return lineTotalAmount;
    }

    public void setLineTotalAmount(BigDecimal lineTotalAmount) {
        this.lineTotalAmount = lineTotalAmount;
    }

    public String getLineTotalCurrency() {
        return lineTotalCurrency;
    }

    public void setLineTotalCurrency(String lineTotalCurrency) {
        this.lineTotalCurrency = lineTotalCurrency;
    }
}
