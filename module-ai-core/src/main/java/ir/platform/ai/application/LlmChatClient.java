package ir.platform.ai.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class LlmChatClient {

    private static final Logger log = LoggerFactory.getLogger(LlmChatClient.class);

    private final RestClient restClient;
    private final List<String> models;
    private final String apiKey;
    private final boolean configured;
    private final String referer;
    private final String title;

    public LlmChatClient(@Value("${app.ai.llm.base-url:https://openrouter.ai/api/v1}") String baseUrl,
                         @Value("${app.ai.llm.api-key:}") String apiKey,
                         @Value("${app.ai.llm.model:nvidia/nemotron-3-ultra-550b-a55b:free}") String model,
                         @Value("${app.ai.llm.fallback-model:nvidia/nemotron-3.5-lightning:free}") String fallbackModel,
                         @Value("${app.ai.llm.timeout-seconds:45}") int timeoutSeconds,
                         @Value("${app.ai.llm.referer:}") String referer,
                         @Value("${app.ai.llm.title:}") String title) {
        this.apiKey = apiKey;
        this.models = modelChain(model, fallbackModel);
        this.configured = apiKey != null && !apiKey.isBlank();
        this.referer = referer;
        this.title = title;
        String resolvedBase = (baseUrl == null || baseUrl.isBlank())
                ? "https://openrouter.ai/api/v1"
                : baseUrl.trim();
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeoutSeconds * 1000);
        factory.setReadTimeout(timeoutSeconds * 1000);
        this.restClient = RestClient.builder().baseUrl(resolvedBase).requestFactory(factory).build();
    }

    public boolean isConfigured() {
        return configured;
    }

    public String getModel() {
        return models.isEmpty() ? "" : models.get(0);
    }

    public String chat(String systemPrompt, List<String> conversation) {
        if (!configured || models.isEmpty()) {
            return null;
        }
        for (String candidate : models) {
            String answer = request(systemPrompt, conversation, candidate);
            if (answer != null && !answer.isBlank()) {
                return answer;
            }
        }
        return null;
    }

    private static List<String> modelChain(String primary, String fallback) {
        Set<String> chain = new LinkedHashSet<>();
        for (String source : List.of(primary == null ? "" : primary, fallback == null ? "" : fallback)) {
            for (String part : source.split(",")) {
                String candidate = part.trim();
                if (!candidate.isBlank()) {
                    chain.add(candidate);
                }
            }
        }
        return new ArrayList<>(chain);
    }

    private String request(String systemPrompt, List<String> conversation, String targetModel) {
        try {
            List<Map<String, String>> messages = new ArrayList<>();
            if (systemPrompt != null && !systemPrompt.isBlank()) {
                messages.add(Map.of("role", "system", "content", systemPrompt));
            }
            for (String turn : conversation) {
                if (turn != null && !turn.isBlank()) {
                    String role = "user";
                    String content = turn.trim();
                    int separator = content.indexOf(':');
                    if (separator > 0) {
                        String prefix = content.substring(0, separator).trim();
                        if ("\u06a9\u0627\u0631\u0628\u0631".equals(prefix)) {
                            content = content.substring(separator + 1).trim();
                        } else if ("\u062f\u0633\u062a\u06cc\u0627\u0631".equals(prefix)) {
                            role = "assistant";
                            content = content.substring(separator + 1).trim();
                        }
                    }
                    if (!content.isBlank()) {
                        messages.add(Map.of("role", role, "content", content));
                    }
                }
            }
            Map<?, ?> response = restClient.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Accept", "application/json")
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36")
                    .header("Origin", "https://openrouter.ai")
                    .header("Authorization", "Bearer " + apiKey)
                    .headers(headers -> {
                        if (referer != null && !referer.isBlank()) {
                            headers.set("HTTP-Referer", referer);
                        }
                        if (title != null && !title.isBlank()) {
                            headers.set("X-Title", title);
                        }
                    })
                    .body(Map.of("model", targetModel, "messages", messages, "temperature", 0.6))
                    .retrieve()
                    .body(Map.class);
            return extractContent(response);
        } catch (Exception e) {
            log.warn("LLM chat request failed for model {}: {}", targetModel, e.getMessage());
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static String extractContent(Map<?, ?> response) {
        if (response == null) {
            return null;
        }
        Object choices = response.get("choices");
        if (!(choices instanceof List<?> list) || list.isEmpty()) {
            return null;
        }
        Object first = list.get(0);
        if (!(first instanceof Map<?, ?> choice)) {
            return null;
        }
        Object message = choice.get("message");
        if (message instanceof Map<?, ?> messageMap && messageMap.get("content") != null) {
            return messageMap.get("content").toString().trim();
        }
        return null;
    }
}
