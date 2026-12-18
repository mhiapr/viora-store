package ir.platform.returns.domain.model;

import ir.platform.shared.kernel.entity.BaseVersionedSoftDeletableAuditableEntity;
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

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "RETURN_REQUEST", schema = "RETURNS")
public class ReturnRequest extends BaseVersionedSoftDeletableAuditableEntity {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "ORDER_REF_ID", nullable = false, updatable = false)
    private UUID orderRefId;

    @Column(name = "SUB_ORDER_REF_ID", nullable = false, updatable = false)
    private UUID subOrderRefId;

    @Column(name = "USER_REF_ID", nullable = false, updatable = false)
    private UUID userRefId;

    @Column(name = "REASON", nullable = false, length = 500)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 30)
    private ReturnStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "REFUND_METHOD", length = 30)
    private RefundMethod refundMethod;

    @OneToMany(mappedBy = "returnRequest", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ReturnItem> items = new ArrayList<>();

    @PrePersist
    void initialize() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (status == null) {
            status = ReturnStatus.PENDING_REVIEW;
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrderRefId() {
        return orderRefId;
    }

    public void setOrderRefId(UUID orderRefId) {
        this.orderRefId = orderRefId;
    }

    public UUID getSubOrderRefId() {
        return subOrderRefId;
    }

    public void setSubOrderRefId(UUID subOrderRefId) {
        this.subOrderRefId = subOrderRefId;
    }

    public UUID getUserRefId() {
        return userRefId;
    }

    public void setUserRefId(UUID userRefId) {
        this.userRefId = userRefId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public ReturnStatus getStatus() {
        return status;
    }

    public void setStatus(ReturnStatus status) {
        this.status = status;
    }

    public RefundMethod getRefundMethod() {
        return refundMethod;
    }

    public void setRefundMethod(RefundMethod refundMethod) {
        this.refundMethod = refundMethod;
    }

    public List<ReturnItem> getItems() {
        return items;
    }
}
