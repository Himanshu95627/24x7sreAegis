package aegis.sre.bff.adapter.orders;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class OrdersClient {

    private final RestClient client;

    public OrdersClient(
            @Qualifier("ordersRestClient") RestClient client) {
        this.client = client;
    }

    public JsonNode createOrder(JsonNode request) {
        return client.post()
                .uri("/api/v1/orders")
                .body(request)
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode getOrder(UUID orderId) {
        return client.get()
                .uri("/api/v1/orders/{id}", orderId)
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode getOrderItems(UUID orderId) {
        return client.get()
                .uri("/api/v1/orders/{id}/items", orderId)
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode payOrder(UUID orderId, JsonNode request) {
        return client.post()
                .uri("/api/v1/orders/{id}/payments", orderId)
                .body(request)
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode cancelOrder(UUID orderId) {
        return client.post()
                .uri("/api/v1/orders/{id}/cancel", orderId)
                .retrieve()
                .body(JsonNode.class);
    }
}
