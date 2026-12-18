package ir.platform.catalog.contracts.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PriceAlertResponse(
        UUID id,
        String sku,
        BigDecimal targetPrice,
        String currency,
        boolean notified,
        boolean matched,
        OffsetDateTime createdAt
) {
}
