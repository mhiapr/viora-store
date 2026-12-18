package ir.platform.bootstrap.integration;

import ir.platform.order.contracts.event.OrderPaidEvent;
import ir.platform.order.contracts.event.OrderPlacedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.concurrent.CompletableFuture;

@Component
public class N8nWebhookForwarder {

    private final RestClient restClient;
    private final boolean enabled;
    private final String baseUrl;

    public N8nWebhookForwarder(@Value("${app.n8n.enabled:false}") boolean enabled,
                               @Value("${app.n8n.webhook-base-url:http://localhost:5678/webhook}") String baseUrl) {
        this.enabled = enabled;
        this.baseUrl = baseUrl == null ? "" : baseUrl.replaceAll("/+$", "");
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(3000);
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    @EventListener
    public void onOrderPlaced(OrderPlacedEvent event) {
        forward("/order-placed", event);
    }

    @EventListener
    public void onOrderPaid(OrderPaidEvent event) {
        forward("/order-paid", event);
    }

    private void forward(String path, Object payload) {
        if (!enabled || baseUrl.isBlank()) {
            return;
        }
        CompletableFuture.runAsync(() -> {
            try {
                restClient.post()
                        .uri(baseUrl + path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(payload)
                        .retrieve()
                        .toBodilessEntity();
            } catch (Exception ignored) {
            }
        });
    }
}
