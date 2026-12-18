package ir.platform.inventory.domain.model;

import ir.platform.shared.kernel.entity.BaseSoftDeletableAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "WAREHOUSE", schema = "INVENTORY")
public class Warehouse extends BaseSoftDeletableAuditableEntity {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "NAME", nullable = false, length = 150)
    private String name;

    @Column(name = "CITY", nullable = false, length = 100)
    private String city;

    @Column(name = "ADDRESS", nullable = false, length = 500)
    private String address;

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
