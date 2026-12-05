package aegis.sre.orders.core.domain.models;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Order {

    private final UUID id;
    private final String customerId;
    private final String currency;

    private final List<OrderItem> items;

    private OrderStatus status;
    private final Instant createdAt;
    private Instant updatedAt;
    private long version;

    private Order(
            UUID id,
            String customerId,
            String currency,
            List<OrderItem> items,
            OrderStatus status,
            Instant createdAt,
            Instant updatedAt,
            long version
    ) {
        if (id == null) {
            throw new IllegalArgumentException("Order ID is required");
        }

        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer ID is required");
        }

        if (currency == null || !currency.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Invalid currency");
        }

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException(
                    "An order must contain at least one item"
            );
        }

        this.id = id;
        this.customerId = customerId;
        this.currency = currency;
        this.items = new ArrayList<>(items);
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.version = version;
    }

    public static Order create(
            String customerId,
            String currency,
            List<OrderItem> items
    ) {
        Instant now = Instant.now();

        return new Order(
                UUID.randomUUID(),
                customerId,
                currency,
                items,
                OrderStatus.CREATED,
                now,
                now,
                0
        );
    }

    public static Order reconstitute(
            UUID id,
            String customerId,
            String currency,
            List<OrderItem> items,
            OrderStatus status,
            Instant createdAt,
            Instant updatedAt,
            long version
    ) {
        return new Order(
                id,
                customerId,
                currency,
                items,
                status,
                createdAt,
                updatedAt,
                version
        );
    }

    public void markPendingPayment() {
        transitionTo(OrderStatus.PENDING_PAYMENT);
    }

    public void confirm() {
        transitionTo(OrderStatus.CONFIRMED);
    }

    public void markPaymentFailed() {
        transitionTo(OrderStatus.PAYMENT_FAILED);
    }

    public void cancel() {
        if (status != OrderStatus.CREATED
                && status != OrderStatus.PENDING_PAYMENT
                && status != OrderStatus.PAYMENT_FAILED) {
            throw new IllegalStateException(
                    "Order cannot be cancelled from status " + status
            );
        }

        transitionTo(OrderStatus.CANCELLED);
    }

    private void transitionTo(OrderStatus newStatus) {
        boolean allowed = switch (status) {
            case CREATED ->
                    newStatus == OrderStatus.PENDING_PAYMENT
                    || newStatus == OrderStatus.CANCELLED;

            case PENDING_PAYMENT ->
                    newStatus == OrderStatus.CONFIRMED
                    || newStatus == OrderStatus.PAYMENT_FAILED
                    || newStatus == OrderStatus.CANCELLED;

            case PAYMENT_FAILED ->
                    newStatus == OrderStatus.PENDING_PAYMENT
                    || newStatus == OrderStatus.CANCELLED;

            case CONFIRMED, CANCELLED -> false;
        };

        if (!allowed) {
            throw new IllegalStateException(
                    "Invalid order transition: " + status
                            + " -> " + newStatus
            );
        }

        this.status = newStatus;
        this.updatedAt = Instant.now();
    }

    public BigDecimal getTotalAmount() {
        return items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public UUID getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getCurrency() {
        return currency;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public long getVersion() {
        return version;
    }
}
