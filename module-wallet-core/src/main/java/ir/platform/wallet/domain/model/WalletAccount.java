package ir.platform.wallet.domain.model;

import ir.platform.shared.kernel.entity.BaseVersionedSoftDeletableAuditableEntity;
import ir.platform.shared.kernel.exception.BusinessRuleViolationException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "WALLET_ACCOUNT", schema = "WALLET")
public class WalletAccount extends BaseVersionedSoftDeletableAuditableEntity {

    @Id
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "USER_REF_ID", nullable = false, updatable = false)
    private UUID userRefId;

    @Column(name = "BALANCE_AMOUNT", nullable = false, precision = 19, scale = 0)
    private BigDecimal balanceAmount;

    @Column(name = "BALANCE_CURRENCY", nullable = false, length = 3)
    private String balanceCurrency;

    @PrePersist
    void initialize() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (balanceAmount == null) {
            balanceAmount = BigDecimal.ZERO;
        }
        if (balanceCurrency == null) {
            balanceCurrency = "IRR";
        }
    }

    public void credit(BigDecimal amount) {
        balanceAmount = balanceAmount.add(amount);
    }

    public void debit(BigDecimal amount) {
        if (balanceAmount.compareTo(amount) < 0) {
            throw new BusinessRuleViolationException("Insufficient wallet balance");
        }
        balanceAmount = balanceAmount.subtract(amount);
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserRefId() {
        return userRefId;
    }

    public void setUserRefId(UUID userRefId) {
        this.userRefId = userRefId;
    }

    public BigDecimal getBalanceAmount() {
        return balanceAmount;
    }

    public String getBalanceCurrency() {
        return balanceCurrency;
    }

    public void setBalanceCurrency(String balanceCurrency) {
        this.balanceCurrency = balanceCurrency;
    }
}
