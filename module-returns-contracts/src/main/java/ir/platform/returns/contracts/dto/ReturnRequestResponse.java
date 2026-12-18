package ir.platform.returns.contracts.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record ReturnRequestResponse(
        UUID id,
        UUID orderRefId,
        UUID subOrderRefId,
        UUID userRefId,
        String reason,
        String status,
        String refundMethod,
        List<ReturnItemResponse> items,
        OffsetDateTime createdAt
) {
}
