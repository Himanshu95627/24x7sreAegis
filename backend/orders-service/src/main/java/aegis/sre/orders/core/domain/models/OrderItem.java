package aegis.sre.orders.core.domain.models;

import java.math.BigDecimal;
import java.util.UUID;

public class OrderItem {

    private final UUID id;
    private final UUID productId;
    private final String productName;
    private final int quantity;
    private final BigDecimal unitPrice;

    private OrderItem(
            UUID id,
            UUID productId,
            String productName,
            int quantity,
            BigDecimal unitPrice
    ) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        if (unitPrice == null || unitPrice.signum() < 0) {
            throw new IllegalArgumentException(
                    "Unit price cannot be negative"
            );
        }

        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public static OrderItem create(
            UUID productId,
            String productName,
            int quantity,
            BigDecimal unitPrice
    ) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID is required");
        }

        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name is required");
        }

        return new OrderItem(
                UUID.randomUUID(),
                productId,
                productName,
                quantity,
                unitPrice
        );
    }

    public static OrderItem reconstitute(
            UUID id,
            UUID productId,
            String productName,
            int quantity,
            BigDecimal unitPrice
    ) {
        return new OrderItem(
                id,
                productId,
                productName,
                quantity,
                unitPrice
        );
    }

    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public UUID getId() {
        return id;
    }

    public UUID getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
}
