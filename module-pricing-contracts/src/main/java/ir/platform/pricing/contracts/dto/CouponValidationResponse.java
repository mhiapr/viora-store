package ir.platform.pricing.contracts.dto;

import java.math.BigDecimal;

public record CouponValidationResponse(
        String code,
        boolean applicable,
        BigDecimal discountAmount
) {
}
