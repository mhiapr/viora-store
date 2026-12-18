package ir.platform.notification.application;

import ir.platform.notification.infrastructure.telegram.TelegramClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TelegramPollingScheduler {

    private final TelegramClient client;
    private final TelegramService telegramService;
    private final boolean enabled;
    private long offset;

    public TelegramPollingScheduler(TelegramClient client,
                                    TelegramService telegramService,
                                    @Value("${app.telegram.polling-enabled:true}") boolean enabled) {
        this.client = client;
        this.telegramService = telegramService;
        this.enabled = enabled;
    }

    @Scheduled(fixedDelayString = "${app.telegram.poll-interval-ms:3000}")
    public void poll() {
        if (!enabled || !client.isConfigured()) {
            return;
        }
        for (Map<String, Object> update : client.getUpdates(offset)) {
            Object updateId = update.get("update_id");
            if (updateId instanceof Number number) {
                offset = number.longValue() + 1;
            }
            try {
                telegramService.handleUpdateMap(update);
            } catch (Exception ignored) {
            }
        }
    }
}
