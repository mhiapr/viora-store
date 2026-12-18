package ir.platform.ai.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class OllamaClient {

    private static final Logger log = LoggerFactory.getLogger(OllamaClient.class);

    private final RestClient restClient;
    private final String model;
    private final AtomicLong lastCheck = new AtomicLong(0);
    private volatile boolean reachable = false;

    public OllamaClient(@Value("${app.ai.ollama.base-url:http://localhost:11434}") String baseUrl,
                        @Value("${app.ai.ollama.model:llama3.1}") String model) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(800);
        factory.setReadTimeout(1500);
        this.restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
        this.model = model;
    }

    public boolean isReachable() {
        long now = System.currentTimeMillis();
        long previous = lastCheck.get();
        if (now - previous < 60_000) {
            return reachable;
        }
        try {
            restClient.get().uri("/api/tags").retrieve().toBodilessEntity();
            reachable = true;
        } catch (Exception e) {
            reachable = false;
        }
        lastCheck.set(now);
        return reachable;
    }

    public String getModel() {
        return model;
    }

    public String generate(String prompt) {
        try {
            Map<?, ?> response = restClient.post()
                    .uri("/api/generate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("model", model, "prompt", prompt, "stream", false))
                    .retrieve()
                    .body(Map.class);
            if (response != null && response.get("response") != null) {
                return response.get("response").toString().trim();
            }
            return null;
        } catch (Exception e) {
            log.warn("Ollama request failed, using fallback: {}", e.getMessage());
            return null;
        }
    }
}
