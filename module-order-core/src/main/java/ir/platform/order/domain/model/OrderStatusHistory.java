package ir.platform.order.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "ORDER_STATUS_HISTORY", schema = "ORDERS")
public class OrderStatusHistory {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "ORDER_ID", nullable = false, updatable = false)
    private UUID orderId;

    @Column(name = "SUB_ORDER_ID", updatable = false)
    private UUID subOrderId;

    @Column(name = "FROM_STATUS", length = 30, updatable = false)
    private String fromStatus;

    @Column(name = "TO_STATUS", nullable = false, length = 30, updatable = false)
    private String toStatus;

    @Column(name = "CHANGED_BY_REF_ID", updatable = false)
    private UUID changedByRefId;

    @Column(name = "CHANGED_AT", nullable = false, updatable = false)
    private OffsetDateTime changedAt;

    @PrePersist
    void prePersist() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (changedAt == null) {
            changedAt = OffsetDateTime.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public UUID getSubOrderId() {
        return subOrderId;
    }

    public void setSubOrderId(UUID subOrderId) {
        this.subOrderId = subOrderId;
    }

    public String getFromStatus() {
        return fromStatus;
    }

    public void setFromStatus(String fromStatus) {
        this.fromStatus = fromStatus;
    }

    public String getToStatus() {
        return toStatus;
    }

    public void setToStatus(String toStatus) {
        this.toStatus = toStatus;
    }

    public UUID getChangedByRefId() {
        return changedByRefId;
    }

    public void setChangedByRefId(UUID changedByRefId) {
        this.changedByRefId = changedByRefId;
    }

    public OffsetDateTime getChangedAt() {
        return changedAt;
    }
}
