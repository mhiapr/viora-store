package ir.platform.pricing.application;

import ir.platform.pricing.contracts.dto.CouponValidationResponse;
import ir.platform.pricing.domain.model.Coupon;
import ir.platform.pricing.domain.model.DiscountType;
import ir.platform.pricing.domain.model.PriceRule;
import ir.platform.pricing.domain.model.PricingTier;
import ir.platform.pricing.infrastructure.persistence.CouponJpaRepository;
import ir.platform.pricing.infrastructure.persistence.CouponUsageJpaRepository;
import ir.platform.pricing.infrastructure.persistence.PriceRuleJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PricingServiceTest {

    private PriceRuleJpaRepository rules;
    private CouponJpaRepository coupons;
    private CouponUsageJpaRepository usages;
    private PricingService service;

    @BeforeEach
    void setUp() {
        rules = mock(PriceRuleJpaRepository.class);
        coupons = mock(CouponJpaRepository.class);
        usages = mock(CouponUsageJpaRepository.class);
        service = new PricingService(rules, coupons, usages);
    }

    @Test
    void tierDiscountUsesHighestMatchingTier() {
        UUID productRefId = UUID.randomUUID();
        PriceRule rule = rule(null, productRefId, tier(1, "0"), tier(10, "5"), tier(50, "12.5"));
        when(rules.findAllByActiveIsTrueAndDeletedAtIsNull()).thenReturn(List.of(rule));

        assertThat(service.tierDiscountPercentage(null, productRefId, 60))
                .isEqualByComparingTo("12.5");
        assertThat(service.tierDiscountPercentage(null, productRefId, 10))
                .isEqualByComparingTo("5");
        assertThat(service.tierDiscountPercentage(null, productRefId, 1))
                .isEqualByComparingTo("0");
    }

    @Test
    void tierDiscountPrefersProductRuleOverCategoryRule() {
        UUID categoryRefId = UUID.randomUUID();
        UUID productRefId = UUID.randomUUID();
        PriceRule categoryRule = rule(categoryRefId, null, tier(1, "20"));
        PriceRule productRule = rule(null, productRefId, tier(1, "7"));
        when(rules.findAllByActiveIsTrueAndDeletedAtIsNull())
                .thenReturn(List.of(categoryRule, productRule));

        assertThat(service.tierDiscountPercentage(categoryRefId, productRefId, 5))
                .isEqualByComparingTo("7");
    }

    @Test
    void tierDiscountIsZeroWithoutRules() {
        when(rules.findAllByActiveIsTrueAndDeletedAtIsNull()).thenReturn(List.of());

        assertThat(service.tierDiscountPercentage(UUID.randomUUID(), UUID.randomUUID(), 100))
                .isEqualByComparingTo("0");
    }

    @Test
    void tierDiscountIsZeroForNonPositiveQuantity() {
        assertThat(service.tierDiscountPercentage(UUID.randomUUID(), UUID.randomUUID(), 0))
                .isEqualByComparingTo("0");
    }

    @Test
    void percentageCouponDiscount() {
        Coupon coupon = coupon("SAVE10", DiscountType.PERCENTAGE, "10", null);
        when(coupons.findByCodeAndDeletedAtIsNull("SAVE10")).thenReturn(Optional.of(coupon));

        assertThat(service.couponDiscountAmount("save10", UUID.randomUUID(), new BigDecimal("500000")))
                .isEqualByComparingTo("50000");
    }

    @Test
    void fixedCouponDiscountIsCappedAtOrderAmount() {
        Coupon coupon = coupon("FLAT", DiscountType.FIXED_AMOUNT, "80000", null);
        when(coupons.findByCodeAndDeletedAtIsNull("FLAT")).thenReturn(Optional.of(coupon));

        assertThat(service.couponDiscountAmount("FLAT", UUID.randomUUID(), new BigDecimal("50000")))
                .isEqualByComparingTo("50000");
        assertThat(service.couponDiscountAmount("FLAT", UUID.randomUUID(), new BigDecimal("200000")))
                .isEqualByComparingTo("80000");
    }

    @Test
    void expiredCouponIsNotApplicable() {
        Coupon coupon = coupon("OLD", DiscountType.PERCENTAGE, "10", null);
        coupon.setValidFrom(OffsetDateTime.now().minusDays(10));
        coupon.setValidUntil(OffsetDateTime.now().minusDays(1));
        when(coupons.findByCodeAndDeletedAtIsNull("OLD")).thenReturn(Optional.of(coupon));

        CouponValidationResponse response = service.validateCoupon("OLD", UUID.randomUUID(), new BigDecimal("1000"));

        assertThat(response.applicable()).isFalse();
        assertThat(response.discountAmount()).isEqualByComparingTo("0");
    }

    @Test
    void couponRespectsPerUserLimit() {
        UUID userRefId = UUID.randomUUID();
        Coupon coupon = coupon("ONCE", DiscountType.PERCENTAGE, "10", 1);
        when(coupons.findByCodeAndDeletedAtIsNull("ONCE")).thenReturn(Optional.of(coupon));
        when(usages.countByCouponId(coupon.getId())).thenReturn(0L);
        when(usages.countByCouponIdAndUserRefId(coupon.getId(), userRefId)).thenReturn(1L);

        assertThat(service.couponDiscountAmount("ONCE", userRefId, new BigDecimal("1000")))
                .isEqualByComparingTo("0");
    }

    @Test
    void unknownCouponIsNotApplicable() {
        when(coupons.findByCodeAndDeletedAtIsNull("NOPE")).thenReturn(Optional.empty());

        CouponValidationResponse response = service.validateCoupon("NOPE", UUID.randomUUID(), new BigDecimal("1000"));

        assertThat(response.applicable()).isFalse();
    }

    @Test
    void blankCouponCodeIsNotApplicable() {
        assertThat(service.couponDiscountAmount("  ", UUID.randomUUID(), new BigDecimal("1000")))
                .isEqualByComparingTo("0");
    }

    private PriceRule rule(UUID categoryRefId, UUID productRefId, PricingTier... tiers) {
        PriceRule rule = new PriceRule();
        TestEntityInitializer.initialize(rule);
        rule.setCategoryRefId(categoryRefId);
        rule.setProductRefId(productRefId);
        rule.setActive(true);
        for (PricingTier tier : tiers) {
            tier.setPriceRule(rule);
            rule.getTiers().add(tier);
        }
        return rule;
    }

    private PricingTier tier(int minQuantity, String discountPercentage) {
        PricingTier tier = new PricingTier();
        TestEntityInitializer.initialize(tier);
        tier.setMinQuantity(minQuantity);
        tier.setDiscountPercentage(new BigDecimal(discountPercentage));
        return tier;
    }

    private Coupon coupon(String code, DiscountType type, String value, Integer perUserLimit) {
        Coupon coupon = new Coupon();
        TestEntityInitializer.initialize(coupon);
        coupon.setCode(code);
        coupon.setDiscountType(type);
        coupon.setDiscountValue(new BigDecimal(value));
        coupon.setUsageLimitPerUser(perUserLimit);
        coupon.setValidFrom(OffsetDateTime.now().minusDays(1));
        coupon.setValidUntil(OffsetDateTime.now().plusDays(1));
        coupon.setActive(true);
        return coupon;
    }
}
