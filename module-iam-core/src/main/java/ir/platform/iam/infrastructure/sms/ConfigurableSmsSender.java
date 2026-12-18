package ir.platform.iam.infrastructure.sms;

import ir.platform.iam.application.SmsSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class ConfigurableSmsSender implements SmsSender {

    private static final Logger log = LoggerFactory.getLogger(ConfigurableSmsSender.class);

    private final RestClient restClient;
    private final boolean configured;
    private final String apiKey;
    private final String sender;

    public ConfigurableSmsSender(@Value("${app.sms.base-url:}") String baseUrl,
                                 @Value("${app.sms.api-key:}") String apiKey,
                                 @Value("${app.sms.sender:}") String sender) {
        this.configured = baseUrl != null && !baseUrl.isBlank()
                && apiKey != null && !apiKey.isBlank();
        String resolvedBase = (baseUrl == null || baseUrl.isBlank()) ? "http://localhost" : baseUrl.trim();
        this.restClient = RestClient.builder().baseUrl(resolvedBase).build();
        this.apiKey = apiKey;
        this.sender = sender;
    }

    @Override
    public boolean isConfigured() {
        return configured;
    }

    @Override
    public boolean send(String phoneNumber, String message) {
        if (!configured) {
            log.info("SMS gateway not configured; message for {} logged only: {}", phoneNumber, message);
            return false;
        }
        try {
            restClient.post()
                    .uri("/sms/send")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + apiKey)
                    .body(Map.of(
                            "sender", sender == null ? "" : sender,
                            "receptor", phoneNumber,
                            "message", message))
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (Exception e) {
            log.warn("Sending SMS to {} failed: {}", phoneNumber, e.getMessage());
            return false;
        }
    }
}
