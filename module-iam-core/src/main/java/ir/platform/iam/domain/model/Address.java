package ir.platform.iam.domain.model;

import ir.platform.shared.kernel.entity.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "IAM_ADDRESS", schema = "IAM")
public class Address extends BaseAuditableEntity {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "USER_ID", nullable = false)
    private UUID userId;

    @Column(name = "RECIPIENT_NAME", nullable = false, length = 150)
    private String recipientName;

    @Column(name = "RECIPIENT_PHONE", nullable = false, length = 20)
    private String recipientPhone;

    @Column(name = "PROVINCE", nullable = false, length = 100)
    private String province;

    @Column(name = "CITY", nullable = false, length = 100)
    private String city;

    @Column(name = "POSTAL_CODE", nullable = false, length = 10)
    private String postalCode;

    @Column(name = "FULL_ADDRESS", nullable = false, length = 500)
    private String fullAddress;

    @Column(name = "IS_DEFAULT", nullable = false)
    @jakarta.persistence.Convert(converter = ir.platform.shared.kernel.entity.BooleanNumericConverter.class)
    private boolean defaultAddress;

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

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public String getRecipientPhone() {
        return recipientPhone;
    }

    public void setRecipientPhone(String recipientPhone) {
        this.recipientPhone = recipientPhone;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getFullAddress() {
        return fullAddress;
    }

    public void setFullAddress(String fullAddress) {
        this.fullAddress = fullAddress;
    }

    public boolean isDefaultAddress() {
        return defaultAddress;
    }

    public void setDefaultAddress(boolean defaultAddress) {
        this.defaultAddress = defaultAddress;
    }
}
