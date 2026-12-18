package ir.platform.wallet.application;

import ir.platform.shared.kernel.exception.BusinessRuleViolationException;
import ir.platform.wallet.contracts.dto.WalletLedgerEntryResponse;
import ir.platform.wallet.contracts.dto.WalletResponse;
import ir.platform.wallet.contracts.port.WalletPort;
import ir.platform.wallet.domain.model.LedgerEntryType;
import ir.platform.wallet.domain.model.ReferenceType;
import ir.platform.wallet.domain.model.WalletAccount;
import ir.platform.wallet.domain.model.WalletLedgerEntry;
import ir.platform.wallet.infrastructure.persistence.WalletAccountJpaRepository;
import ir.platform.wallet.infrastructure.persistence.WalletLedgerEntryJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class WalletService implements WalletPort {

    private final WalletAccountJpaRepository accounts;
    private final WalletLedgerEntryJpaRepository entries;

    public WalletService(WalletAccountJpaRepository accounts, WalletLedgerEntryJpaRepository entries) {
        this.accounts = accounts;
        this.entries = entries;
    }

    @Transactional
    public WalletResponse getOrCreate(UUID userRefId) {
        return toResponse(resolveAccount(userRefId));
    }

    @Transactional(readOnly = true)
    @Override
    public BigDecimal balance(UUID userRefId) {
        return accounts.findByUserRefIdAndDeletedAtIsNull(userRefId)
                .map(WalletAccount::getBalanceAmount)
                .orElse(BigDecimal.ZERO);
    }

    @Transactional
    @Override
    public void credit(UUID userRefId, BigDecimal amount, String referenceType, UUID referenceId) {
        apply(userRefId, amount, referenceType, referenceId, LedgerEntryType.CREDIT);
    }

    @Transactional
    @Override
    public void debit(UUID userRefId, BigDecimal amount, String referenceType, UUID referenceId) {
        apply(userRefId, amount, referenceType, referenceId, LedgerEntryType.DEBIT);
    }

    @Transactional
    public WalletLedgerEntryResponse creditOperation(UUID userRefId, BigDecimal amount,
                                                     String referenceType, UUID referenceId) {
        return toEntryResponse(apply(userRefId, amount, referenceType, referenceId, LedgerEntryType.CREDIT));
    }

    @Transactional
    public WalletLedgerEntryResponse debitOperation(UUID userRefId, BigDecimal amount,
                                                    String referenceType, UUID referenceId) {
        return toEntryResponse(apply(userRefId, amount, referenceType, referenceId, LedgerEntryType.DEBIT));
    }

    @Transactional(readOnly = true)
    public List<WalletLedgerEntryResponse> statement(UUID userRefId) {
        WalletAccount account = accounts.findByUserRefIdAndDeletedAtIsNull(userRefId)
                .orElse(null);
        if (account == null) {
            return List.of();
        }
        return entries.findByWalletAccountIdOrderByCreatedAtDesc(account.getId()).stream()
                .map(this::toEntryResponse)
                .toList();
    }

    private WalletLedgerEntry apply(UUID userRefId, BigDecimal amount, String referenceType,
                                    UUID referenceId, LedgerEntryType type) {
        if (amount == null || amount.signum() <= 0) {
            throw new BusinessRuleViolationException("Wallet amount must be positive");
        }
        ReferenceType reference;
        try {
            reference = ReferenceType.valueOf(referenceType.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new BusinessRuleViolationException("Unknown wallet reference type: " + referenceType);
        }
        WalletAccount account = resolveAccount(userRefId);
        if (type == LedgerEntryType.CREDIT) {
            account.credit(amount);
        } else {
            account.debit(amount);
        }
        accounts.save(account);

        WalletLedgerEntry entry = new WalletLedgerEntry();
        entry.setWalletAccount(account);
        entry.setEntryType(type);
        entry.setAmount(amount);
        entry.setCurrency(account.getBalanceCurrency());
        entry.setBalanceAfter(account.getBalanceAmount());
        entry.setReferenceType(reference);
        entry.setReferenceId(referenceId);
        return entries.save(entry);
    }

    private WalletAccount resolveAccount(UUID userRefId) {
        return accounts.findByUserRefIdAndDeletedAtIsNull(userRefId)
                .orElseGet(() -> {
                    WalletAccount created = new WalletAccount();
                    created.setUserRefId(userRefId);
                    created.setBalanceCurrency("IRR");
                    return accounts.save(created);
                });
    }

    private WalletResponse toResponse(WalletAccount account) {
        return new WalletResponse(
                account.getId(),
                account.getUserRefId(),
                account.getBalanceAmount(),
                account.getBalanceCurrency());
    }

    private WalletLedgerEntryResponse toEntryResponse(WalletLedgerEntry entry) {
        return new WalletLedgerEntryResponse(
                entry.getId(),
                entry.getEntryType().name(),
                entry.getAmount(),
                entry.getCurrency(),
                entry.getBalanceAfter(),
                entry.getReferenceType().name(),
                entry.getReferenceId(),
                entry.getCreatedAt());
    }
}
