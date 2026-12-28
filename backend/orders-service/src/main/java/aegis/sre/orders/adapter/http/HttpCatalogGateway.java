package aegis.sre.orders.adapter.http;

import aegis.sre.orders.core.port.CatalogGateway;
import aegis.sre.orders.core.port.InsufficientStockException;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
public class HttpCatalogGateway implements CatalogGateway {

    private final RestClient client;

    public HttpCatalogGateway(
            @Qualifier("catalogRestClient") RestClient client
    ) {
        this.client = client;
    }

    @Override
    public Optional<CatalogProduct> findProduct(UUID productId) {
        try {
            return Optional.ofNullable(
                    client.get()
                            .uri("/api/v1/products/{id}", productId)
                            .retrieve()
                            .body(CatalogProduct.class)
            );
        } catch (HttpClientErrorException.NotFound exception) {
            return Optional.empty();
        }
    }

    @Override
    public void reserveStock(UUID orderId, Map<UUID, Integer> quantities) {
        try {
            client.put()
                    .uri("/api/v1/stock-reservations/{id}", orderId)
                    .body(Map.of("quantities", quantities))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.Conflict exception) {
            JsonNode body = exception.getResponseBodyAs(JsonNode.class);
            throw new InsufficientStockException(
                    body == null
                            ? "Insufficient stock"
                            : body.path("message").asText("Insufficient stock")
            );
        }
    }

    @Override
    public void releaseStock(UUID orderId) {
        client.delete()
                .uri("/api/v1/stock-reservations/{id}", orderId)
                .retrieve()
                .toBodilessEntity();
    }
}
