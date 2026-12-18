package ir.platform.notification.contracts.dto;

import jakarta.validation.constraints.NotBlank;

public record SendNotificationRequest(
        @NotBlank String templateCode
) {
}
