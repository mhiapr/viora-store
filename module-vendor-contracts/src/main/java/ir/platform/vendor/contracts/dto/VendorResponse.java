package ir.platform.vendor.contracts.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record VendorResponse(
        UUID id,
        UUID ownerUserRefId,
        String businessName,
        String nationalId,
        String status,
        BigDecimal defaultCommissionRate,
        OffsetDateTime createdAt
) {
}
