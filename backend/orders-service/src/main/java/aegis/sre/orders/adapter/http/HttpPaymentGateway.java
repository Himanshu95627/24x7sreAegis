package aegis.sre.orders.adapter.http;

import aegis.sre.orders.core.domain.models.PaymentOutcome;
import aegis.sre.orders.core.port.PaymentGateway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.UUID;

@Component
public class HttpPaymentGateway implements PaymentGateway {

    private final RestClient client;

    public HttpPaymentGateway(
            @Qualifier("paymentsRestClient") RestClient client
    ) {
        this.client = client;
    }

    @Override
    public PaymentView getOrCreate(
            UUID orderId,
            BigDecimal amount,
            String currency
    ) {
        return client.post()
                .uri("/api/v1/payments")
                // Derived from the order, so an order can never be paid twice.
                .header("Idempotency-Key", "order-" + orderId)
                .body(Map.of(
                        "orderId", orderId,
                        "amount", amount.setScale(2, RoundingMode.UNNECESSARY),
                        "currency", currency
                ))
                .retrieve()
                .body(PaymentView.class);
    }

    @Override
    public PaymentView authorize(UUID paymentId, PaymentOutcome outcome) {
        return client.post()
                .uri("/api/v1/payments/{id}/authorize", paymentId)
                .body(Map.of("outcome", outcome))
                .retrieve()
                .body(PaymentView.class);
    }

    @Override
    public PaymentView reconcile(UUID paymentId) {
        return post("/api/v1/payments/{id}/reconcile", paymentId);
    }

    @Override
    public PaymentView capture(UUID paymentId) {
        return post("/api/v1/payments/{id}/capture", paymentId);
    }

    private PaymentView post(String path, UUID paymentId) {
        return client.post()
                .uri(path, paymentId)
                .retrieve()
                .body(PaymentView.class);
    }
}
