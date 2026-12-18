package ir.platform.order.contracts.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        String status,
        BigDecimal totalAmount,
        String currency,
        OffsetDateTime createdAt,
        List<SubOrderResponse> subOrders
) {
}
