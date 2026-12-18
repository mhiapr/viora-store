package ir.platform.notification.infrastructure.telegram;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class TelegramClient {

    private static final Logger log = LoggerFactory.getLogger(TelegramClient.class);
    private static final int MAX_MESSAGE_LENGTH = 4000;

    private final RestClient restClient;
    private final String botToken;
    private final boolean configured;

    public TelegramClient(@Value("${app.telegram.base-url:https://api.telegram.org}") String baseUrl,
                          @Value("${app.telegram.bot-token:}") String botToken,
                          @Value("${app.telegram.timeout-seconds:15}") int timeoutSeconds) {
        this.botToken = botToken == null ? "" : botToken.trim();
        this.configured = !this.botToken.isBlank();
        String resolvedBase = (baseUrl == null || baseUrl.isBlank())
                ? "https://api.telegram.org"
                : baseUrl.trim();
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeoutSeconds * 1000);
        factory.setReadTimeout(timeoutSeconds * 1000);
        this.restClient = RestClient.builder().baseUrl(resolvedBase).requestFactory(factory).build();
    }

    public boolean isConfigured() {
        return configured;
    }

    public boolean sendMessage(long chatId, String text) {
        return sendMessage(chatId, text, null);
    }

    public boolean sendMessage(long chatId, String text, Map<String, Object> replyMarkup) {
        if (!configured || text == null || text.isBlank()) {
            return false;
        }
        String payload = text.length() > MAX_MESSAGE_LENGTH
                ? text.substring(0, MAX_MESSAGE_LENGTH)
                : text;
        try {
            Map<String, Object> body = new java.util.HashMap<>();
            body.put("chat_id", chatId);
            body.put("text", payload);
            body.put("disable_web_page_preview", true);
            if (replyMarkup != null) {
                body.put("reply_markup", replyMarkup);
            }
            Map<?, ?> response = restClient.post()
                    .uri("/bot" + botToken + "/sendMessage")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);
            return response != null && Boolean.TRUE.equals(response.get("ok"));
        } catch (Exception e) {
            log.warn("Telegram sendMessage failed for chat {}: {}", chatId, sanitize(e.getMessage()));
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getUpdates(long offset) {
        if (!configured) {
            return List.of();
        }
        try {
            Map<?, ?> response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/bot" + botToken + "/getUpdates")
                            .queryParam("offset", offset)
                            .queryParam("timeout", 0)
                            .build())
                    .retrieve()
                    .body(Map.class);
            if (response == null || !Boolean.TRUE.equals(response.get("ok"))) {
                return List.of();
            }
            Object result = response.get("result");
            if (!(result instanceof List<?> list)) {
                return List.of();
            }
            List<Map<String, Object>> updates = new ArrayList<>();
            for (Object item : list) {
                if (item instanceof Map<?, ?> map) {
                    updates.add((Map<String, Object>) map);
                }
            }
            return updates;
        } catch (Exception e) {
            log.debug("Telegram getUpdates failed: {}", sanitize(e.getMessage()));
            return List.of();
        }
    }
    private String sanitize(String message) {
        if (message == null || botToken.isBlank()) {
            return message;
        }
        return message.replace(botToken, "***");
    }
}
