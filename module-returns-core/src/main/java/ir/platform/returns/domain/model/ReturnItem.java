package ir.platform.returns.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "RETURN_ITEM", schema = "RETURNS")
public class ReturnItem {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "RETURN_REQUEST_ID", nullable = false)
    private ReturnRequest returnRequest;

    @Column(name = "ORDER_ITEM_REF_ID", nullable = false, updatable = false)
    private UUID orderItemRefId;

    @Column(name = "QUANTITY", nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "QUALITY_CHECK_RESULT", length = 30)
    private QualityCheckResult qualityCheckResult;

    @PrePersist
    void assignId() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }

    public UUID getId() {
        return id;
    }

    public ReturnRequest getReturnRequest() {
        return returnRequest;
    }

    public void setReturnRequest(ReturnRequest returnRequest) {
        this.returnRequest = returnRequest;
    }

    public UUID getOrderItemRefId() {
        return orderItemRefId;
    }

    public void setOrderItemRefId(UUID orderItemRefId) {
        this.orderItemRefId = orderItemRefId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public QualityCheckResult getQualityCheckResult() {
        return qualityCheckResult;
    }

    public void setQualityCheckResult(QualityCheckResult qualityCheckResult) {
        this.qualityCheckResult = qualityCheckResult;
    }
}
