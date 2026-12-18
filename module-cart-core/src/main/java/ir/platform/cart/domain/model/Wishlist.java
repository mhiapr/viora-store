package ir.platform.cart.domain.model;

import ir.platform.shared.kernel.entity.BaseSoftDeletableAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "WISHLIST", schema = "CART")
public class Wishlist extends BaseSoftDeletableAuditableEntity {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "USER_REF_ID", nullable = false)
    private UUID userRefId;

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
}
