package ir.platform.pricing.contracts.port;

import java.math.BigDecimal;
import java.util.UUID;

public interface PricingPort {

    BigDecimal tierDiscountPercentage(UUID categoryRefId, UUID productRefId, int quantity);

    BigDecimal couponDiscountAmount(String code, UUID userRefId, BigDecimal orderAmount);
}
