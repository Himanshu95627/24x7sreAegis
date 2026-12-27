package aegis.sre.bff.resource.controller;

import aegis.sre.bff.core.AegisBffService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/bff")
public class BffController {

    private final AegisBffService bffService;

    public BffController(AegisBffService bffService) {
        this.bffService = bffService;
    }

    // ---------------- CATALOG ----------------

    @GetMapping("/products")
    public JsonNode getProducts() {
        return bffService.getProducts();
    }

    @GetMapping("/products/{id}")
    public JsonNode getProduct(@PathVariable UUID id) {
        return bffService.getProduct(id);
    }

    @PostMapping("/products")
    public ResponseEntity<JsonNode> createProduct(
            @RequestBody JsonNode request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(bffService.createProduct(request));
    }

    @PutMapping("/products/{id}")
    public JsonNode updateProduct(
            @PathVariable UUID id,
            @RequestBody JsonNode request) {

        return bffService.updateProduct(id, request);
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable UUID id) {

        bffService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // ---------------- ORDERS ----------------

    @PostMapping("/orders")
    public ResponseEntity<JsonNode> createOrder(
            @RequestBody JsonNode request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(bffService.createOrder(request));
    }

    @GetMapping("/orders/{id}")
    public JsonNode getOrder(@PathVariable UUID id) {
        return bffService.getOrder(id);
    }

    @GetMapping("/orders/{id}/items")
    public JsonNode getOrderItems(@PathVariable UUID id) {
        return bffService.getOrderItems(id);
    }

    @PostMapping("/orders/{id}/payments")
    public JsonNode payOrder(
            @PathVariable UUID id,
            @RequestBody(required = false) JsonNode request) {
        return bffService.payOrder(
                id,
                request == null
                        ? JsonNodeFactory.instance.objectNode()
                        : request
        );
    }

    @PostMapping("/orders/{id}/cancel")
    public JsonNode cancelOrder(@PathVariable UUID id) {
        return bffService.cancelOrder(id);
    }

    // ---------------- PAYMENTS ----------------

    @PostMapping("/payments")
    public ResponseEntity<JsonNode> createPayment(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody JsonNode request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(bffService.createPayment(request, idempotencyKey));
    }

    @GetMapping("/payments/{id}")
    public JsonNode getPayment(@PathVariable UUID id) {
        return bffService.getPayment(id);
    }

    @PostMapping("/payments/{id}/authorize")
    public JsonNode authorizePayment(
            @PathVariable UUID id,
            @RequestBody JsonNode request) {

        return bffService.authorizePayment(id, request);
    }

    @PostMapping("/payments/{id}/capture")
    public JsonNode capturePayment(@PathVariable UUID id) {
        return bffService.capturePayment(id);
    }

    @PostMapping("/payments/{id}/refund")
    public JsonNode refundPayment(@PathVariable UUID id) {
        return bffService.refundPayment(id);
    }
}
