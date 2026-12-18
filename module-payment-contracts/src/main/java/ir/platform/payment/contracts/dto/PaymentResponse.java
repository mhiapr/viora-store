package ir.platform.payment.contracts.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID orderRefId,
        String gatewayType,
        String gatewayReferenceId,
        BigDecimal amount,
        String currency,
        String status
) {
}
