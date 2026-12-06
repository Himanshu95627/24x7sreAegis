package aegis.sre.bff.adapter.payments;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class PaymentsClient {

    private final RestClient client;

    public PaymentsClient(
            @Qualifier("paymentsRestClient") RestClient client) {
        this.client = client;
    }

    public JsonNode createPayment(
            JsonNode request,
            String idempotencyKey) {

        return client.post()
                .uri("/api/v1/payments")
                .header("Idempotency-Key", idempotencyKey)
                .body(request)
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode getPayment(UUID paymentId) {
        return client.get()
                .uri("/api/v1/payments/{id}", paymentId)
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode authorizePayment(
            UUID paymentId,
            JsonNode request) {

        return client.post()
                .uri("/api/v1/payments/{id}/authorize", paymentId)
                .body(request)
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode capturePayment(UUID paymentId) {
        return client.post()
                .uri("/api/v1/payments/{id}/capture", paymentId)
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode refundPayment(UUID paymentId) {
        return client.post()
                .uri("/api/v1/payments/{id}/refund", paymentId)
                .retrieve()
                .body(JsonNode.class);
    }
}
