package ir.platform.pricing.contracts.port;

import ir.platform.pricing.contracts.dto.CouponResponse;

import java.util.List;

public interface CouponOffersPort {

    List<CouponResponse> activeCoupons();
}
