package ir.platform.pricing.application;

import ir.platform.pricing.contracts.dto.CouponResponse;
import ir.platform.pricing.contracts.dto.CouponUsageResponse;
import ir.platform.pricing.contracts.dto.CouponValidationResponse;
import ir.platform.pricing.contracts.dto.CreateCouponRequest;
import ir.platform.pricing.contracts.dto.CreatePriceRuleRequest;
import ir.platform.pricing.contracts.dto.PriceRuleResponse;
import ir.platform.pricing.contracts.dto.TierRequest;
import ir.platform.pricing.contracts.dto.TierResponse;
import ir.platform.pricing.contracts.port.CouponOffersPort;
import ir.platform.pricing.contracts.port.PricingPort;
import ir.platform.pricing.domain.model.Coupon;
import ir.platform.pricing.domain.model.CouponUsage;
import ir.platform.pricing.domain.model.DiscountType;
import ir.platform.pricing.domain.model.PriceRule;
import ir.platform.pricing.domain.model.PricingTier;
import ir.platform.pricing.infrastructure.persistence.CouponJpaRepository;
import ir.platform.pricing.infrastructure.persistence.CouponUsageJpaRepository;
import ir.platform.pricing.infrastructure.persistence.PriceRuleJpaRepository;
import ir.platform.shared.kernel.exception.BusinessRuleViolationException;
import ir.platform.shared.kernel.exception.ConflictException;
import ir.platform.shared.kernel.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PricingService implements PricingPort, CouponOffersPort {

    private static final String TIERED_B2B = "TIERED_B2B";
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final PriceRuleJpaRepository rules;
    private final CouponJpaRepository coupons;
    private final CouponUsageJpaRepository usages;

    public PricingService(PriceRuleJpaRepository rules,
                          CouponJpaRepository coupons,
                          CouponUsageJpaRepository usages) {
        this.rules = rules;
        this.coupons = coupons;
        this.usages = usages;
    }

    @Transactional
    public PriceRuleResponse createRule(CreatePriceRuleRequest request) {
        if (request.categoryRefId() == null && request.productRefId() == null) {
            throw new BusinessRuleViolationException("Price rule must target a category or a product");
        }
        PriceRule rule = new PriceRule();
        rule.setCategoryRefId(request.categoryRefId());
        rule.setProductRefId(request.productRefId());
        rule.setActive(true);
        for (TierRequest tierRequest : request.tiers()) {
            PricingTier tier = new PricingTier();
            tier.setPriceRule(rule);
            tier.setMinQuantity(tierRequest.minQuantity());
            tier.setDiscountPercentage(tierRequest.discountPercentage());
            rule.getTiers().add(tier);
        }
        return toResponse(rules.save(rule));
    }

    @Transactional(readOnly = true)
    public List<PriceRuleResponse> listRules() {
        return rules.findAllByDeletedAtIsNullOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public BigDecimal tierDiscountPercentage(UUID categoryRefId, UUID productRefId, int quantity) {
        if (quantity <= 0) {
            return BigDecimal.ZERO;
        }
        List<PriceRule> activeRules = rules.findAllByActiveIsTrueAndDeletedAtIsNull();
        Optional<PriceRule> productRule = activeRules.stream()
                .filter(rule -> productRefId != null && productRefId.equals(rule.getProductRefId()))
                .findFirst();
        Optional<PriceRule> categoryRule = activeRules.stream()
                .filter(rule -> categoryRefId != null && categoryRefId.equals(rule.getCategoryRefId()))
                .findFirst();
        PriceRule rule = productRule.orElseGet(() -> categoryRule.orElse(null));
        if (rule == null) {
            return BigDecimal.ZERO;
        }
        return rule.getTiers().stream()
                .filter(tier -> tier.getMinQuantity() <= quantity)
                .max(Comparator.comparingInt(PricingTier::getMinQuantity))
                .map(PricingTier::getDiscountPercentage)
                .orElse(BigDecimal.ZERO);
    }

    @Transactional
    public CouponResponse createCoupon(CreateCouponRequest request) {
        String code = request.code().trim().toUpperCase();
        if (coupons.existsByCodeAndDeletedAtIsNull(code)) {
            throw new ConflictException("Coupon code already exists: " + code);
        }
        if (!request.validUntil().isAfter(request.validFrom())) {
            throw new BusinessRuleViolationException("Coupon valid-until must be after valid-from");
        }
        DiscountType type;
        try {
            type = DiscountType.valueOf(request.discountType().trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new BusinessRuleViolationException("Unknown discount type: " + request.discountType());
        }
        if (type == DiscountType.PERCENTAGE && request.discountValue().compareTo(HUNDRED) > 0) {
            throw new BusinessRuleViolationException("Percentage discount cannot exceed 100");
        }
        Coupon coupon = new Coupon();
        coupon.setCode(code);
        coupon.setDiscountType(type);
        coupon.setDiscountValue(request.discountValue());
        coupon.setUsageLimitTotal(request.usageLimitTotal());
        coupon.setUsageLimitPerUser(request.usageLimitPerUser() == null ? 1 : request.usageLimitPerUser());
        coupon.setValidFrom(request.validFrom());
        coupon.setValidUntil(request.validUntil());
        coupon.setActive(true);
        return toResponse(coupons.save(coupon));
    }

    @Transactional(readOnly = true)
    public List<CouponResponse> listCoupons() {
        return coupons.findAllByDeletedAtIsNullOrderByCodeAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CouponResponse> wheelCoupons() {
        OffsetDateTime now = OffsetDateTime.now();
        return coupons.findAllByDeletedAtIsNullOrderByCodeAsc().stream()
                .filter(Coupon::isActive)
                .filter(coupon -> coupon.isCurrentlyValid(now))
                .filter(coupon -> coupon.getUsageLimitTotal() == null
                        || usages.countByCouponId(coupon.getId()) < coupon.getUsageLimitTotal())
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CouponResponse> activeCoupons() {
        return wheelCoupons();
    }

    @Transactional(readOnly = true)
    public CouponValidationResponse validateCoupon(String code, UUID userRefId, BigDecimal orderAmount) {
        Optional<Coupon> coupon = usableCoupon(code, userRefId);
        if (coupon.isEmpty()) {
            return new CouponValidationResponse(code, false, BigDecimal.ZERO);
        }
        return new CouponValidationResponse(code, true, discountAmount(coupon.get(), orderAmount));
    }

    @Transactional(readOnly = true)
    @Override
    public BigDecimal couponDiscountAmount(String code, UUID userRefId, BigDecimal orderAmount) {
        return usableCoupon(code, userRefId)
                .map(coupon -> discountAmount(coupon, orderAmount))
                .orElse(BigDecimal.ZERO);
    }

    @Transactional
    public CouponUsageResponse redeemCoupon(String code, UUID userRefId, UUID orderRefId) {
        Coupon coupon = usableCoupon(code, userRefId)
                .orElseThrow(() -> new BusinessRuleViolationException("Coupon is not applicable: " + code));
        CouponUsage usage = new CouponUsage();
        usage.setCoupon(coupon);
        usage.setUserRefId(userRefId);
        usage.setOrderRefId(orderRefId);
        return toUsageResponse(usages.save(usage));
    }

    @Transactional(readOnly = true)
    public List<CouponUsageResponse> listUsages(String code) {
        Coupon coupon = coupons.findByCodeAndDeletedAtIsNull(code.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));
        return usages.findByCouponIdOrderByUsedAtDesc(coupon.getId()).stream()
                .map(this::toUsageResponse)
                .toList();
    }

    private Optional<Coupon> usableCoupon(String code, UUID userRefId) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        return coupons.findByCodeAndDeletedAtIsNull(code.trim().toUpperCase())
                .filter(coupon -> coupon.isCurrentlyValid(OffsetDateTime.now()))
                .filter(coupon -> coupon.getUsageLimitTotal() == null
                        || usages.countByCouponId(coupon.getId()) < coupon.getUsageLimitTotal())
                .filter(coupon -> coupon.getUsageLimitPerUser() == null
                        || usages.countByCouponIdAndUserRefId(coupon.getId(), userRefId)
                        < coupon.getUsageLimitPerUser());
    }

    private BigDecimal discountAmount(Coupon coupon, BigDecimal orderAmount) {
        if (orderAmount == null || orderAmount.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {
            return orderAmount.multiply(coupon.getDiscountValue())
                    .divide(HUNDRED, 0, RoundingMode.HALF_UP);
        }
        return coupon.getDiscountValue().min(orderAmount);
    }

    private PriceRuleResponse toResponse(PriceRule rule) {
        List<TierResponse> tiers = rule.getTiers().stream()
                .sorted(Comparator.comparingInt(PricingTier::getMinQuantity))
                .map(tier -> new TierResponse(tier.getId(), tier.getMinQuantity(), tier.getDiscountPercentage()))
                .toList();
        return new PriceRuleResponse(
                rule.getId(),
                rule.getRuleType(),
                rule.getCategoryRefId(),
                rule.getProductRefId(),
                rule.isActive(),
                tiers);
    }

    private CouponResponse toResponse(Coupon coupon) {
        return new CouponResponse(
                coupon.getId(),
                coupon.getCode(),
                coupon.getDiscountType().name(),
                coupon.getDiscountValue(),
                coupon.getUsageLimitTotal(),
                coupon.getUsageLimitPerUser(),
                coupon.getValidFrom(),
                coupon.getValidUntil(),
                coupon.isActive());
    }

    private CouponUsageResponse toUsageResponse(CouponUsage usage) {
        return new CouponUsageResponse(
                usage.getId(),
                usage.getCoupon().getId(),
                usage.getCoupon().getCode(),
                usage.getUserRefId(),
                usage.getOrderRefId(),
                usage.getUsedAt());
    }
}
