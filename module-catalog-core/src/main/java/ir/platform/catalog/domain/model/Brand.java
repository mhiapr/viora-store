package ir.platform.catalog.domain.model;

import ir.platform.shared.kernel.entity.BaseVersionedSoftDeletableAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "BRAND", schema = "CATALOG")
public class Brand extends BaseVersionedSoftDeletableAuditableEntity {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "NAME", nullable = false, length = 150)
    private String name;

    @Column(name = "SLUG", nullable = false, length = 200)
    private String slug;

    @Column(name = "LOGO_URL", length = 500)
    private String logoUrl;

    @Column(name = "IS_ACTIVE", nullable = false)
    @jakarta.persistence.Convert(converter = ir.platform.shared.kernel.entity.BooleanNumericConverter.class)
    private boolean active;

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
