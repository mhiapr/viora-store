package ir.platform.vendor.application;

import ir.platform.shared.kernel.exception.BusinessRuleViolationException;
import ir.platform.shared.kernel.exception.ConflictException;
import ir.platform.shared.kernel.exception.ResourceNotFoundException;
import ir.platform.vendor.contracts.dto.CommissionOverrideRequest;
import ir.platform.vendor.contracts.dto.CommissionOverrideResponse;
import ir.platform.vendor.contracts.dto.CommissionRateResponse;
import ir.platform.vendor.contracts.dto.CreatePayoutRequest;
import ir.platform.vendor.contracts.dto.CreateVendorRequest;
import ir.platform.vendor.contracts.dto.LedgerEntryResponse;
import ir.platform.vendor.contracts.dto.PayoutResponse;
import ir.platform.vendor.contracts.dto.VendorResponse;
import ir.platform.vendor.contracts.port.VendorPort;
import ir.platform.vendor.domain.model.CommissionRateOverride;
import ir.platform.vendor.domain.model.LedgerEntryType;
import ir.platform.vendor.domain.model.PayoutStatus;
import ir.platform.vendor.domain.model.Vendor;
import ir.platform.vendor.domain.model.VendorLedgerEntry;
import ir.platform.vendor.domain.model.VendorPayout;
import ir.platform.vendor.domain.model.VendorStatus;
import ir.platform.vendor.infrastructure.persistence.CommissionRateOverrideJpaRepository;
import ir.platform.vendor.infrastructure.persistence.VendorJpaRepository;
import ir.platform.vendor.infrastructure.persistence.VendorLedgerEntryJpaRepository;
import ir.platform.vendor.infrastructure.persistence.VendorPayoutJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class VendorService implements VendorPort {

    private static final BigDecimal DEFAULT_COMMISSION_RATE = new BigDecimal("20.00");
    private static final String DEFAULT_CURRENCY = "IRR";

    private final VendorJpaRepository vendors;
    private final CommissionRateOverrideJpaRepository overrides;
    private final VendorLedgerEntryJpaRepository ledger;
    private final VendorPayoutJpaRepository payouts;

    public VendorService(VendorJpaRepository vendors,
                         CommissionRateOverrideJpaRepository overrides,
                         VendorLedgerEntryJpaRepository ledger,
                         VendorPayoutJpaRepository payouts) {
        this.vendors = vendors;
        this.overrides = overrides;
        this.ledger = ledger;
        this.payouts = payouts;
    }

    @Transactional
    public VendorResponse register(UUID ownerUserId, CreateVendorRequest request) {
        String nationalId = request.nationalId().trim();
        if (vendors.existsByNationalIdAndDeletedAtIsNull(nationalId)) {
            throw new ConflictException("Vendor with this national ID already exists");
        }
        Vendor vendor = new Vendor();
        vendor.setOwnerUserRefId(ownerUserId);
        vendor.setBusinessName(request.businessName().trim());
        vendor.setNationalId(nationalId);
        vendor.setStatus(VendorStatus.PENDING_REVIEW);
        vendor.setDefaultCommissionRate(request.defaultCommissionRate() == null
                ? DEFAULT_COMMISSION_RATE
                : request.defaultCommissionRate());
        return toResponse(vendors.save(vendor));
    }

    @Transactional(readOnly = true)
    public List<VendorResponse> list() {
        return vendors.findAllByDeletedAtIsNullOrderByBusinessNameAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VendorResponse get(UUID vendorId) {
        return toResponse(requireVendor(vendorId));
    }

    @Transactional(readOnly = true)
    public VendorResponse getByOwner(UUID ownerUserId) {
        Vendor vendor = vendors.findByOwnerUserRefIdAndDeletedAtIsNull(ownerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor profile not found"));
        return toResponse(vendor);
    }

    @Transactional
    public VendorResponse updateStatus(UUID vendorId, String status) {
        Vendor vendor = requireVendor(vendorId);
        VendorStatus target;
        try {
            target = VendorStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new BusinessRuleViolationException("Unknown vendor status: " + status);
        }
        vendor.setStatus(target);
        return toResponse(vendors.save(vendor));
    }

    @Transactional
    public VendorResponse updateDefaultCommission(UUID vendorId, BigDecimal rate) {
        validateRate(rate);
        Vendor vendor = requireVendor(vendorId);
        vendor.setDefaultCommissionRate(rate);
        return toResponse(vendors.save(vendor));
    }

    @Transactional
    public CommissionOverrideResponse upsertOverride(UUID vendorId, CommissionOverrideRequest request) {
        validateRate(request.rate());
        Vendor vendor = requireVendor(vendorId);
        CommissionRateOverride override = overrides
                .findByVendorIdAndCategoryRefIdAndDeletedAtIsNull(vendorId, request.categoryRefId())
                .orElseGet(() -> {
                    CommissionRateOverride created = new CommissionRateOverride();
                    created.setVendor(vendor);
                    created.setCategoryRefId(request.categoryRefId());
                    return created;
                });
        override.setRate(request.rate());
        return toOverrideResponse(overrides.save(override));
    }

    @Transactional(readOnly = true)
    public List<CommissionOverrideResponse> listOverrides(UUID vendorId) {
        requireVendor(vendorId);
        return overrides.findByVendorIdAndDeletedAtIsNullOrderByCategoryRefIdAsc(vendorId).stream()
                .map(this::toOverrideResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CommissionRateResponse resolveRate(UUID vendorId, UUID categoryRefId) {
        return new CommissionRateResponse(vendorId, categoryRefId, commissionRate(vendorId, categoryRefId));
    }

    @Transactional(readOnly = true)
    @Override
    public BigDecimal commissionRate(UUID vendorId, UUID categoryRefId) {
        Vendor vendor = requireVendor(vendorId);
        if (categoryRefId == null) {
            return vendor.getDefaultCommissionRate();
        }
        return overrides.findByVendorIdAndCategoryRefIdAndDeletedAtIsNull(vendorId, categoryRefId)
                .map(CommissionRateOverride::getRate)
                .orElse(vendor.getDefaultCommissionRate());
    }

    @Transactional
    @Override
    public void recordCommission(UUID vendorId, UUID subOrderRefId, BigDecimal amount, String currency) {
        Vendor vendor = requireVendor(vendorId);
        BigDecimal balance = currentBalance(vendorId).add(amount);
        appendLedger(vendor, subOrderRefId, LedgerEntryType.COMMISSION_DEDUCTED, amount,
                currency == null ? DEFAULT_CURRENCY : currency, balance);
    }

    @Transactional(readOnly = true)
    public List<LedgerEntryResponse> listLedger(UUID vendorId) {
        requireVendor(vendorId);
        return ledger.findByVendorIdOrderByCreatedAtDesc(vendorId).stream()
                .map(this::toLedgerResponse)
                .toList();
    }

    @Transactional
    public PayoutResponse createPayout(UUID vendorId, CreatePayoutRequest request) {
        Vendor vendor = requireVendor(vendorId);
        VendorPayout payout = new VendorPayout();
        payout.setVendor(vendor);
        payout.setAmount(request.amount());
        payout.setCurrency(request.currency() == null || request.currency().isBlank()
                ? DEFAULT_CURRENCY
                : request.currency().toUpperCase());
        payout.setScheduledAt(request.scheduledAt());
        return toPayoutResponse(payouts.save(payout));
    }

    @Transactional(readOnly = true)
    public List<PayoutResponse> listPayouts(UUID vendorId) {
        requireVendor(vendorId);
        return payouts.findByVendorIdOrderByScheduledAtDesc(vendorId).stream()
                .map(this::toPayoutResponse)
                .toList();
    }

    @Transactional
    public PayoutResponse completePayout(UUID vendorId, UUID payoutId) {
        Vendor vendor = requireVendor(vendorId);
        VendorPayout payout = payouts.findByIdAndVendorId(payoutId, vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("Payout not found"));
        if (payout.getStatus() != PayoutStatus.PENDING) {
            throw new BusinessRuleViolationException("Only pending payouts can be completed");
        }
        payout.complete();
        payouts.save(payout);
        BigDecimal balance = currentBalance(vendorId).subtract(payout.getAmount());
        appendLedger(vendor, null, LedgerEntryType.PAYOUT_SETTLED, payout.getAmount().negate(),
                payout.getCurrency(), balance);
        return toPayoutResponse(payout);
    }

    private BigDecimal currentBalance(UUID vendorId) {
        return ledger.findByVendorIdOrderByCreatedAtDesc(vendorId).stream()
                .map(VendorLedgerEntry::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void appendLedger(Vendor vendor, UUID subOrderRefId, LedgerEntryType type,
                              BigDecimal amount, String currency, BigDecimal balanceAfter) {
        VendorLedgerEntry entry = new VendorLedgerEntry();
        entry.setVendor(vendor);
        entry.setSubOrderRefId(subOrderRefId);
        entry.setEntryType(type);
        entry.setAmount(amount);
        entry.setCurrency(currency);
        entry.setBalanceAfter(balanceAfter);
        ledger.save(entry);
    }

    private Vendor requireVendor(UUID vendorId) {
        return vendors.findByIdAndDeletedAtIsNull(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));
    }

    private void validateRate(BigDecimal rate) {
        if (rate == null || rate.signum() < 0 || rate.compareTo(new BigDecimal("100")) > 0) {
            throw new BusinessRuleViolationException("Commission rate must be between 0 and 100");
        }
    }

    private VendorResponse toResponse(Vendor vendor) {
        return new VendorResponse(
                vendor.getId(),
                vendor.getOwnerUserRefId(),
                vendor.getBusinessName(),
                vendor.getNationalId(),
                vendor.getStatus().name(),
                vendor.getDefaultCommissionRate(),
                vendor.getCreatedAt());
    }

    private CommissionOverrideResponse toOverrideResponse(CommissionRateOverride override) {
        return new CommissionOverrideResponse(
                override.getId(),
                override.getVendor().getId(),
                override.getCategoryRefId(),
                override.getRate());
    }

    private LedgerEntryResponse toLedgerResponse(VendorLedgerEntry entry) {
        return new LedgerEntryResponse(
                entry.getId(),
                entry.getVendor().getId(),
                entry.getSubOrderRefId(),
                entry.getEntryType().name(),
                entry.getAmount(),
                entry.getCurrency(),
                entry.getBalanceAfter(),
                entry.getCreatedAt());
    }

    private PayoutResponse toPayoutResponse(VendorPayout payout) {
        return new PayoutResponse(
                payout.getId(),
                payout.getVendor().getId(),
                payout.getAmount(),
                payout.getCurrency(),
                payout.getStatus().name(),
                payout.getScheduledAt(),
                payout.getCompletedAt());
    }
}
