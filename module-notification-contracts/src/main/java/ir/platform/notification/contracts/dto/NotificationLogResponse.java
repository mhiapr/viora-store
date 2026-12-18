package ir.platform.notification.contracts.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record NotificationLogResponse(
        UUID id,
        UUID userRefId,
        String channel,
        String templateCode,
        String status,
        OffsetDateTime sentAt
) {
}
