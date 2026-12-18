package ir.platform.shared.kernel.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;

@MappedSuperclass
public abstract class BaseVersionedAuditableEntity extends BaseAuditableEntity {

    @Version
    @Column(name = "VERSION", nullable = false)
    private Long version;

    public Long getVersion() {
        return version;
    }
}
