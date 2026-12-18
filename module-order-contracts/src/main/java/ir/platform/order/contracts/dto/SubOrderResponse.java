package ir.platform.order.contracts.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record SubOrderResponse(
        UUID id,
        UUID vendorRefId,
        String status,
        String trackingCode,
        BigDecimal subtotalAmount,
        String currency,
        List<OrderItemResponse> items
) {
}
