package ir.platform.notification.contracts.dto;

import jakarta.validation.constraints.NotBlank;

public record TelegramBroadcastRequest(@NotBlank String message) {
}
