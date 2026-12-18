package ir.platform.returns.contracts.dto;

import java.util.UUID;

public record ReturnItemResponse(
        UUID id,
        UUID orderItemRefId,
        int quantity,
        String qualityCheckResult
) {
}
