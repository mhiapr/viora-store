package ir.platform.inventory.contracts.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record StockReservationResponse(
        UUID id,
        UUID stockItemId,
        String sku,
        int quantity,
        String status,
        OffsetDateTime expiresAt,
        OffsetDateTime createdAt,
        OffsetDateTime resolvedAt
) {
}
