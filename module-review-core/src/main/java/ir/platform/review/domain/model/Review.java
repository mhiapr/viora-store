package ir.platform.review.domain.model;

import ir.platform.shared.kernel.entity.BaseVersionedSoftDeletableAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "REVIEW", schema = "REVIEW")
public class Review extends BaseVersionedSoftDeletableAuditableEntity {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "USER_REF_ID", nullable = false)
    private UUID userRefId;

    @Column(name = "PRODUCT_REF_ID", nullable = false)
    private UUID productRefId;

    @Column(name = "ORDER_ITEM_REF_ID", nullable = false)
    private UUID orderItemRefId;

    @Column(name = "RATING", nullable = false)
    private int rating;

    @Column(name = "REVIEW_COMMEN", length = 2000)
    private String comment;

    @Enumerated(EnumType.STRING)
    @Column(name = "MODERATION_STATUS", nullable = false, length = 20)
    private ModerationStatus moderationStatus;

    @Column(name = "MODERATED_BY_REF_ID")
    private UUID moderatedByRefId;

    @Column(name = "MODERATED_AT")
    private OffsetDateTime moderatedAt;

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

    public UUID getProductRefId() {
        return productRefId;
    }

    public void setProductRefId(UUID productRefId) {
        this.productRefId = productRefId;
    }

    public UUID getOrderItemRefId() {
        return orderItemRefId;
    }

    public void setOrderItemRefId(UUID orderItemRefId) {
        this.orderItemRefId = orderItemRefId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public ModerationStatus getModerationStatus() {
        return moderationStatus;
    }

    public void setModerationStatus(ModerationStatus moderationStatus) {
        this.moderationStatus = moderationStatus;
    }

    public UUID getModeratedByRefId() {
        return moderatedByRefId;
    }

    public void setModeratedByRefId(UUID moderatedByRefId) {
        this.moderatedByRefId = moderatedByRefId;
    }

    public OffsetDateTime getModeratedAt() {
        return moderatedAt;
    }

    public void setModeratedAt(OffsetDateTime moderatedAt) {
        this.moderatedAt = moderatedAt;
    }
}
