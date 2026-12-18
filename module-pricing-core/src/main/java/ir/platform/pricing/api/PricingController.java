package ir.platform.pricing.api;

import ir.platform.pricing.application.PricingService;
import ir.platform.pricing.contracts.dto.CouponResponse;
import ir.platform.pricing.contracts.dto.CouponUsageResponse;
import ir.platform.pricing.contracts.dto.CouponValidationResponse;
import ir.platform.pricing.contracts.dto.CreateCouponRequest;
import ir.platform.pricing.contracts.dto.CreatePriceRuleRequest;
import ir.platform.pricing.contracts.dto.PriceRuleResponse;
import ir.platform.pricing.contracts.dto.RedeemCouponRequest;
import ir.platform.pricing.contracts.dto.TierDiscountResponse;
import ir.platform.pricing.contracts.dto.ValidateCouponRequest;
import ir.platform.shared.kernel.exception.UnauthorizedException;
import ir.platform.shared.kernel.web.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/pricing")
public class PricingController {

    private final PricingService pricingService;

    public PricingController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    @PostMapping("/rules")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PriceRuleResponse> createRule(@Valid @RequestBody CreatePriceRuleRequest request) {
        return ApiResponse.of(pricingService.createRule(request));
    }

    @GetMapping("/rules")
    public ApiResponse<List<PriceRuleResponse>> listRules() {
        return ApiResponse.of(pricingService.listRules());
    }

    @GetMapping("/tier-discount")
    public ApiResponse<TierDiscountResponse> tierDiscount(@RequestParam(required = false) UUID categoryRefId,
                                                          @RequestParam(required = false) UUID productRefId,
                                                          @RequestParam int quantity) {
        return ApiResponse.of(new TierDiscountResponse(
                quantity,
                pricingService.tierDiscountPercentage(categoryRefId, productRefId, quantity)));
    }

    @PostMapping("/coupons")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CouponResponse> createCoupon(@Valid @RequestBody CreateCouponRequest request) {
        return ApiResponse.of(pricingService.createCoupon(request));
    }

    @GetMapping("/coupons")
    public ApiResponse<List<CouponResponse>> listCoupons() {
        return ApiResponse.of(pricingService.listCoupons());
    }

    @GetMapping("/coupons/wheel")
    public ApiResponse<List<CouponResponse>> wheelCoupons() {
        return ApiResponse.of(pricingService.wheelCoupons());
    }

    @PostMapping("/coupons/validate")
    public ApiResponse<CouponValidationResponse> validateCoupon(Authentication authentication,
                                                                @Valid @RequestBody ValidateCouponRequest request) {
        return ApiResponse.of(pricingService.validateCoupon(
                request.code(), userId(authentication), request.orderAmount()));
    }

    @PostMapping("/coupons/redeem")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CouponUsageResponse> redeemCoupon(Authentication authentication,
                                                         @Valid @RequestBody RedeemCouponRequest request) {
        return ApiResponse.of(pricingService.redeemCoupon(
                request.code(), userId(authentication), request.orderRefId()));
    }

    @GetMapping("/coupons/{code}/usages")
    public ApiResponse<List<CouponUsageResponse>> listUsages(@PathVariable String code) {
        return ApiResponse.of(pricingService.listUsages(code));
    }

    private static UUID userId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new UnauthorizedException("Authentication required");
        }
        return UUID.fromString(authentication.getName());
    }
}
