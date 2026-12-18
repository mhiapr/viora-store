package ir.platform.inventory.domain.model;

import ir.platform.shared.kernel.entity.BaseVersionedSoftDeletableAuditableEntity;
import ir.platform.shared.kernel.exception.BusinessRuleViolationException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "STOCK_ITEM", schema = "INVENTORY")
public class StockItem extends BaseVersionedSoftDeletableAuditableEntity {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "WAREHOUSE_ID", nullable = false)
    private Warehouse warehouse;

    @Column(name = "SKU", nullable = false, length = 64)
    private String sku;

    @Column(name = "QUANTITY_ON_HAND", nullable = false)
    private int quantityOnHand;

    @Column(name = "QUANTITY_RESERVED", nullable = false)
    private int quantityReserved;

    @Column(name = "LOW_STOCK_THRESHOLD", nullable = false)
    private int lowStockThreshold;

    @PrePersist
    void assignId() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }

    public int availableQuantity() {
        return quantityOnHand - quantityReserved;
    }

    public boolean isLowStock() {
        return availableQuantity() <= lowStockThreshold;
    }

    public void adjust(int delta) {
        int target = quantityOnHand + delta;
        if (target < 0) {
            throw new BusinessRuleViolationException("Quantity on hand cannot be negative");
        }
        if (target < quantityReserved) {
            throw new BusinessRuleViolationException("Quantity on hand cannot drop below reserved quantity");
        }
        quantityOnHand = target;
    }

    public void reserve(int quantity) {
        if (quantity <= 0) {
            throw new BusinessRuleViolationException("Reservation quantity must be positive");
        }
        if (availableQuantity() < quantity) {
            throw new BusinessRuleViolationException("Insufficient stock for SKU " + sku);
        }
        quantityReserved += quantity;
    }

    public void release(int quantity) {
        if (quantity <= 0 || quantity > quantityReserved) {
            throw new BusinessRuleViolationException("Invalid release quantity");
        }
        quantityReserved -= quantity;
    }

    public void consume(int quantity) {
        if (quantity <= 0 || quantity > quantityReserved) {
            throw new BusinessRuleViolationException("Invalid consume quantity");
        }
        quantityReserved -= quantity;
        quantityOnHand -= quantity;
    }

    public UUID getId() {
        return id;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public int getQuantityOnHand() {
        return quantityOnHand;
    }

    public void setQuantityOnHand(int quantityOnHand) {
        this.quantityOnHand = quantityOnHand;
    }

    public int getQuantityReserved() {
        return quantityReserved;
    }

    public void setQuantityReserved(int quantityReserved) {
        this.quantityReserved = quantityReserved;
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(int lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
    }
}
