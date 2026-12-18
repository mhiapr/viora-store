package ir.platform.order.contracts.event;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderPaidEvent(
        UUID orderId,
        UUID userRefId,
        BigDecimal totalAmount,
        String currency
) {
}
