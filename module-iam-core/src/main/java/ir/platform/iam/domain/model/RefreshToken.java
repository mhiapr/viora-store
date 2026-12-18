package ir.platform.iam.domain.model;

import ir.platform.shared.kernel.entity.BaseAppendOnlyEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "IAM_REFRESH_TOKEN", schema = "IAM")
public class RefreshToken extends BaseAppendOnlyEntity {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "USER_ID", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "TOKEN_HASH", nullable = false, length = 255, updatable = false)
    private String tokenHash;

    @Column(name = "EXPIRES_AT", nullable = false, updatable = false)
    private OffsetDateTime expiresAt;

    @Column(name = "REVOKED", nullable = false)
    @jakarta.persistence.Convert(converter = ir.platform.shared.kernel.entity.BooleanNumericConverter.class)
    private boolean revoked;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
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

    public String getTokenHash() {
        return tokenHash;
    }

    public void setTokenHash(String tokenHash) {
        this.tokenHash = tokenHash;
    }

    public OffsetDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(OffsetDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isRevoked() {
        return revoked;
    }

    public void setRevoked(boolean revoked) {
        this.revoked = revoked;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
