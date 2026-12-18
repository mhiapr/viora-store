package ir.platform.notification.contracts.dto;

public record TelegramLinkStartResponse(
        String code,
        String deepLink,
        String botUsername,
        boolean configured
) {
}
