package ir.platform.ai.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class ImageGenerationClient {

    private static final Logger log = LoggerFactory.getLogger(ImageGenerationClient.class);

    private final RestClient restClient;
    private final String model;
    private final String apiKey;
    private final boolean configured;

    public ImageGenerationClient(@Value("${app.ai.image.base-url:https://api.openai.com/v1}") String baseUrl,
                                 @Value("${app.ai.image.api-key:}") String apiKey,
                                 @Value("${app.ai.image.model:gpt-image-1}") String model,
                                 @Value("${app.ai.image.timeout-seconds:90}") int timeoutSeconds) {
        this.apiKey = apiKey;
        this.model = model;
        this.configured = apiKey != null && !apiKey.isBlank();
        String resolvedBase = (baseUrl == null || baseUrl.isBlank()) ? "https://api.openai.com/v1" : baseUrl.trim();
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeoutSeconds * 1000);
        factory.setReadTimeout(timeoutSeconds * 1000);
        this.restClient = RestClient.builder().baseUrl(resolvedBase).requestFactory(factory).build();
    }

    public boolean isConfigured() {
        return configured;
    }

    public String generate(String prompt) {
        if (!configured) {
            return null;
        }
        try {
            Map<?, ?> response = restClient.post()
                    .uri("/images/generations")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + apiKey)
                    .body(Map.of("model", model, "prompt", prompt, "n", 1, "size", "1024x1024"))
                    .retrieve()
                    .body(Map.class);
            return extractImage(response);
        } catch (Exception e) {
            log.warn("Image generation request failed: {}", e.getMessage());
            return null;
        }
    }

    private static String extractImage(Map<?, ?> response) {
        if (response == null) {
            return null;
        }
        Object data = response.get("data");
        if (!(data instanceof List<?> list) || list.isEmpty()) {
            return null;
        }
        Object first = list.get(0);
        if (!(first instanceof Map<?, ?> item)) {
            return null;
        }
        if (item.get("url") != null) {
            return item.get("url").toString().trim();
        }
        if (item.get("b64_json") != null) {
            return "data:image/png;base64," + item.get("b64_json").toString().trim();
        }
        return null;
    }
}
