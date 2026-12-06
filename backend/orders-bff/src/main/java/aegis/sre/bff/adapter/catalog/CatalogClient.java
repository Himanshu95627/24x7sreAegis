package aegis.sre.bff.adapter.catalog;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class CatalogClient {

    private final RestClient client;

    public CatalogClient(
            @Qualifier("catalogRestClient") RestClient client) {
        this.client = client;
    }

    public JsonNode getProducts() {
        return client.get()
                .uri("/api/products")
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode getProduct(UUID productId) {
        return client.get()
                .uri("/api/products/{id}", productId)
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode createProduct(JsonNode request) {
        return client.post()
                .uri("/api/products")
                .body(request)
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode updateProduct(UUID productId, JsonNode request) {
        return client.put()
                .uri("/api/products/{id}", productId)
                .body(request)
                .retrieve()
                .body(JsonNode.class);
    }

    public void deleteProduct(UUID productId) {
        client.delete()
                .uri("/api/products/{id}", productId)
                .retrieve()
                .toBodilessEntity();
    }
}
