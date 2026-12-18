package ir.platform.notification.contracts.port;

import ir.platform.notification.contracts.dto.TelegramLinkStartResponse;

import java.util.UUID;

public interface TelegramPort {

    boolean isConfigured();

    boolean isLinked(String phoneNumber);

    boolean sendToPhone(String phoneNumber, String message);

    boolean sendToUser(UUID userId, String message);

    boolean sendToChatId(long chatId, String message);

    int broadcast(String message);

    TelegramLinkStartResponse startLink(String phoneNumber);

    boolean handleUpdate(String updateJson);

    int linkedCount();
}
