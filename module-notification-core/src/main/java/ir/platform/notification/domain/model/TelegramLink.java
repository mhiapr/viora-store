package ir.platform.notification.domain.model;

import ir.platform.shared.kernel.entity.BaseVersionedSoftDeletableAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "TELEGRAM_LINK", schema = "NOTIFICATION")
public class TelegramLink extends BaseVersionedSoftDeletableAuditableEntity {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "PHONE_NUMBER", nullable = false, length = 20)
    private String phoneNumber;

    @Column(name = "CHAT_ID")
    private Long chatId;

    @Column(name = "LINK_CODE", length = 20)
    private String linkCode;

    @Column(name = "LINK_CODE_EXPIRES_AT")
    private OffsetDateTime linkCodeExpiresAt;

    @Column(name = "LINKED_AT")
    private OffsetDateTime linkedAt;

    @PrePersist
    void assignId() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }

    public UUID getId() {
        return id;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Long getChatId() {
        return chatId;
    }

    public void setChatId(Long chatId) {
        this.chatId = chatId;
    }

    public String getLinkCode() {
        return linkCode;
    }

    public void setLinkCode(String linkCode) {
        this.linkCode = linkCode;
    }

    public OffsetDateTime getLinkCodeExpiresAt() {
        return linkCodeExpiresAt;
    }

    public void setLinkCodeExpiresAt(OffsetDateTime linkCodeExpiresAt) {
        this.linkCodeExpiresAt = linkCodeExpiresAt;
    }

    public OffsetDateTime getLinkedAt() {
        return linkedAt;
    }

    public void setLinkedAt(OffsetDateTime linkedAt) {
        this.linkedAt = linkedAt;
    }
}
