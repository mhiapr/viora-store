package ir.platform.vendor.contracts.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CommissionOverrideResponse(
        UUID id,
        UUID vendorId,
        UUID categoryRefId,
        BigDecimal rate
) {
}
