package ir.platform.ai.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Component
public class RerankClient {

    private static final Logger log = LoggerFactory.getLogger(RerankClient.class);

    private final RestClient restClient;
    private final String model;
    private final String apiKey;
    private final boolean configured;
    private final String referer;
    private final String title;

    public RerankClient(@Value("${app.ai.llm.base-url:https://openrouter.ai/api/v1}") String baseUrl,
                        @Value("${app.ai.llm.api-key:}") String apiKey,
                        @Value("${app.ai.rerank.model:nvidia/nemotron-3.5-rerank-8b:free}") String model,
                        @Value("${app.ai.llm.timeout-seconds:45}") int timeoutSeconds,
                        @Value("${app.ai.llm.referer:}") String referer,
                        @Value("${app.ai.llm.title:}") String title) {
        this.apiKey = apiKey;
        this.model = model;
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
        return model;
    }

    public List<Integer> rank(String query, List<String> documents, int topN) {
        if (!configured || query == null || query.isBlank() || documents == null || documents.isEmpty()) {
            return List.of();
        }
        try {
            List<Map<String, String>> docs = new ArrayList<>();
            for (String document : documents) {
                docs.add(Map.of("text", document == null ? "" : document));
            }
            Map<?, ?> response = restClient.post()
                    .uri("/rerank")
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
                    .body(Map.of("model", model, "query", query, "documents", docs, "top_n", topN))
                    .retrieve()
                    .body(Map.class);
            return extractOrder(response);
        } catch (Exception e) {
            log.warn("Rerank request failed: {}", e.getMessage());
            return List.of();
        }
    }

    private static List<Integer> extractOrder(Map<?, ?> response) {
        if (response == null) {
            return List.of();
        }
        Object results = response.get("results");
        if (!(results instanceof List<?> list) || list.isEmpty()) {
            return List.of();
        }
        List<int[]> scored = new ArrayList<>();
        for (Object item : list) {
            if (item instanceof Map<?, ?> map && map.get("index") instanceof Number index) {
                double score = map.get("relevance_score") instanceof Number value ? value.doubleValue() : 0d;
                scored.add(new int[]{index.intValue(), (int) Math.round(score * 1_000_000)});
            }
        }
        return scored.stream()
                .sorted(Comparator.comparingInt((int[] pair) -> pair[1]).reversed())
                .map(pair -> pair[0])
                .toList();
    }
}
