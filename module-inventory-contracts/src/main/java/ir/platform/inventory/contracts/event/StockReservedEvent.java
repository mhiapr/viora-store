package ir.platform.inventory.contracts.event;

import java.time.OffsetDateTime;
import java.util.UUID;

public record StockReservedEvent(
        UUID reservationId,
        String sku,
        int quantity,
        UUID cartItemRefId,
        OffsetDateTime occurredAt
) {
}
