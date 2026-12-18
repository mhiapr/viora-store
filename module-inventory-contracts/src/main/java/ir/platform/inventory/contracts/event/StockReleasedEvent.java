package ir.platform.inventory.contracts.event;

import java.time.OffsetDateTime;
import java.util.UUID;

public record StockReleasedEvent(
        UUID reservationId,
        String sku,
        int quantity,
        OffsetDateTime occurredAt
) {
}
