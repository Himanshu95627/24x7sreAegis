package aegis.sre.bff.core;


import aegis.sre.bff.adapter.catalog.CatalogClient;
import aegis.sre.bff.adapter.orders.OrdersClient;
import aegis.sre.bff.adapter.payments.PaymentsClient;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AegisBffService {

    private static final Logger log =
            LoggerFactory.getLogger(AegisBffService.class);

    private final CatalogClient catalogClient;
    private final OrdersClient ordersClient;
    private final PaymentsClient paymentsClient;

    public AegisBffService(
            CatalogClient catalogClient,
            OrdersClient ordersClient,
            PaymentsClient paymentsClient) {

        this.catalogClient = catalogClient;
        this.ordersClient = ordersClient;
        this.paymentsClient = paymentsClient;
    }

    // ---------------- CATALOG ----------------

    public JsonNode getProducts() {
        log.info("event=bff.catalog.get_products");
        return catalogClient.getProducts();
    }

    public JsonNode getProduct(UUID productId) {
        log.info("event=bff.catalog.get_product productId={}", productId);
        return catalogClient.getProduct(productId);
    }

    public JsonNode createProduct(JsonNode request) {
        log.info("event=bff.catalog.create_product");
        return catalogClient.createProduct(request);
    }

    public JsonNode updateProduct(UUID productId, JsonNode request) {
        log.info("event=bff.catalog.update_product productId={}", productId);
        return catalogClient.updateProduct(productId, request);
    }

    public void deleteProduct(UUID productId) {
        log.info("event=bff.catalog.delete_product productId={}", productId);
        catalogClient.deleteProduct(productId);
    }

    // ---------------- ORDERS ----------------

    public JsonNode createOrder(JsonNode request) {
        log.info("event=bff.orders.create");
        return ordersClient.createOrder(request);
    }

    public JsonNode getOrder(UUID orderId) {
        log.info("event=bff.orders.get orderId={}", orderId);
        return ordersClient.getOrder(orderId);
    }

    public JsonNode getOrderItems(UUID orderId) {
        log.info("event=bff.orders.get_items orderId={}", orderId);
        return ordersClient.getOrderItems(orderId);
    }

    public JsonNode payOrder(UUID orderId, JsonNode request) {
        log.info("event=bff.orders.pay orderId={}", orderId);
        return ordersClient.payOrder(orderId, request);
    }

    public JsonNode cancelOrder(UUID orderId) {
        log.info("event=bff.orders.cancel orderId={}", orderId);
        return ordersClient.cancelOrder(orderId);
    }

    // ---------------- PAYMENTS ----------------

    public JsonNode createPayment(
            JsonNode request,
            String idempotencyKey) {

        log.info("event=bff.payments.create");
        return paymentsClient.createPayment(request, idempotencyKey);
    }

    public JsonNode getPayment(UUID paymentId) {
        log.info("event=bff.payments.get paymentId={}", paymentId);
        return paymentsClient.getPayment(paymentId);
    }

    public JsonNode authorizePayment(
            UUID paymentId,
            JsonNode request) {

        log.info("event=bff.payments.authorize paymentId={}", paymentId);
        return paymentsClient.authorizePayment(paymentId, request);
    }

    public JsonNode capturePayment(UUID paymentId) {
        log.info("event=bff.payments.capture paymentId={}", paymentId);
        return paymentsClient.capturePayment(paymentId);
    }

    public JsonNode refundPayment(UUID paymentId) {
        log.info("event=bff.payments.refund paymentId={}", paymentId);
        return paymentsClient.refundPayment(paymentId);
    }
}
