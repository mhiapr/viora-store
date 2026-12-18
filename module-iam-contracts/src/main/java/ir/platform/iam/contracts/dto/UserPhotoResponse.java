package ir.platform.iam.contracts.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UserPhotoResponse(
        UUID id,
        String url,
        OffsetDateTime createdAt
) {
}
