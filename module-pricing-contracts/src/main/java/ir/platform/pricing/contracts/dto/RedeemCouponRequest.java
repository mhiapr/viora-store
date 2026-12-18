package ir.platform.pricing.contracts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RedeemCouponRequest(
        @NotBlank String code,
        @NotNull UUID orderRefId
) {
}
