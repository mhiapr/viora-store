package ir.platform.wallet.application;

import ir.platform.shared.kernel.exception.BusinessRuleViolationException;
import ir.platform.wallet.contracts.dto.WalletLedgerEntryResponse;
import ir.platform.wallet.contracts.dto.WalletResponse;
import ir.platform.wallet.domain.model.WalletAccount;
import ir.platform.wallet.domain.model.WalletLedgerEntry;
import ir.platform.wallet.infrastructure.persistence.WalletAccountJpaRepository;
import ir.platform.wallet.infrastructure.persistence.WalletLedgerEntryJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WalletServiceTest {

    private WalletAccountJpaRepository accounts;
    private WalletLedgerEntryJpaRepository entries;
    private WalletService service;

    @BeforeEach
    void setUp() {
        accounts = mock(WalletAccountJpaRepository.class);
        entries = mock(WalletLedgerEntryJpaRepository.class);
        service = new WalletService(accounts, entries);
        when(accounts.save(any(WalletAccount.class))).thenAnswer(invocation -> {
            WalletAccount account = invocation.getArgument(0);
            TestEntityInitializer.initialize(account);
            return account;
        });
        when(entries.save(any(WalletLedgerEntry.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void creditCreatesAccountWhenMissing() {
        UUID userRefId = UUID.randomUUID();
        when(accounts.findByUserRefIdAndDeletedAtIsNull(userRefId)).thenReturn(Optional.empty());

        WalletLedgerEntryResponse entry = service.creditOperation(
                userRefId, new BigDecimal("100000"), "TOPUP", null);

        assertThat(entry.entryType()).isEqualTo("CREDIT");
        assertThat(entry.amount()).isEqualByComparingTo("100000");
        assertThat(entry.balanceAfter()).isEqualByComparingTo("100000");
        assertThat(entry.referenceType()).isEqualTo("TOPUP");
        assertThat(entry.currency()).isEqualTo("IRR");
    }

    @Test
    void debitReducesExistingBalance() {
        UUID userRefId = UUID.randomUUID();
        WalletAccount account = existingAccount(userRefId, "250000");
        when(accounts.findByUserRefIdAndDeletedAtIsNull(userRefId)).thenReturn(Optional.of(account));

        WalletLedgerEntryResponse entry = service.debitOperation(
                userRefId, new BigDecimal("50000"), "purchase_payment", UUID.randomUUID());

        assertThat(entry.balanceAfter()).isEqualByComparingTo("200000");
        assertThat(account.getBalanceAmount()).isEqualByComparingTo("200000");
        verify(accounts).save(account);
    }

    @Test
    void debitRejectsInsufficientBalance() {
        UUID userRefId = UUID.randomUUID();
        when(accounts.findByUserRefIdAndDeletedAtIsNull(userRefId))
                .thenReturn(Optional.of(existingAccount(userRefId, "1000")));

        assertThatThrownBy(() -> service.debitOperation(
                userRefId, new BigDecimal("5000"), "PURCHASE_PAYMENT", null))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("Insufficient");
    }

    @Test
    void rejectsNonPositiveAmount() {
        assertThatThrownBy(() -> service.creditOperation(
                UUID.randomUUID(), BigDecimal.ZERO, "TOPUP", null))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("positive");
    }

    @Test
    void rejectsUnknownReferenceType() {
        assertThatThrownBy(() -> service.creditOperation(
                UUID.randomUUID(), new BigDecimal("10"), "SOMETHING", null))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("Unknown wallet reference type");
    }

    @Test
    void balanceIsZeroWhenAccountMissing() {
        UUID userRefId = UUID.randomUUID();
        when(accounts.findByUserRefIdAndDeletedAtIsNull(userRefId)).thenReturn(Optional.empty());

        assertThat(service.balance(userRefId)).isEqualByComparingTo("0");
    }

    @Test
    void statementIsEmptyWhenAccountMissing() {
        UUID userRefId = UUID.randomUUID();
        when(accounts.findByUserRefIdAndDeletedAtIsNull(userRefId)).thenReturn(Optional.empty());

        assertThat(service.statement(userRefId)).isEmpty();
    }

    @Test
    void getOrCreateReturnsPersistedAccount() {
        UUID userRefId = UUID.randomUUID();
        when(accounts.findByUserRefIdAndDeletedAtIsNull(userRefId)).thenReturn(Optional.empty());

        WalletResponse response = service.getOrCreate(userRefId);

        assertThat(response.userRefId()).isEqualTo(userRefId);
        assertThat(response.balanceAmount()).isEqualByComparingTo("0");
    }

    private WalletAccount existingAccount(UUID userRefId, String balance) {
        WalletAccount account = new WalletAccount();
        TestEntityInitializer.initialize(account);
        account.setUserRefId(userRefId);
        account.credit(new BigDecimal(balance));
        return account;
    }
}
