package ir.platform.review.contracts.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ReviewResponse(
        UUID id,
        UUID productRefId,
        UUID userRefId,
        int rating,
        String comment,
        String moderationStatus,
        OffsetDateTime createdAt
) {
}
