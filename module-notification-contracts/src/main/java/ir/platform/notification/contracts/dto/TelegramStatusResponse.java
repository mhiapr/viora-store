package ir.platform.notification.contracts.dto;

public record TelegramStatusResponse(boolean configured, String botUsername, int linkedCount) {
}
