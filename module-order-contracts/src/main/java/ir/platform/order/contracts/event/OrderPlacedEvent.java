package ir.platform.order.contracts.event;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderPlacedEvent(
        UUID orderId,
        UUID userRefId,
        BigDecimal totalAmount,
        String currency
) {
}
