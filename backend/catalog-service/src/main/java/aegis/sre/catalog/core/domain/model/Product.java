package aegis.sre.catalog.core.domain.model;

import java.time.Instant;
import java.util.Objects;

public final class Product {
    private final ProductId id;
    private String name;
    private String description;
    private String imageUrl;
    private Money price;
    private int stock;
    private final Instant createdAt;
    private Instant updatedAt;

    private Product(ProductId id, String name, String description, String imageUrl, Money price, int stock, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.price = price;
        this.stock = stock;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Product reconstitute(
            ProductId id,
            String name,
            String description,
            String imageUrl,
            Money price,
            int stock,
            Instant createdAt,
            Instant updatedAt
    ) {
        return new Product(
                id,
                name,
                description,
                imageUrl,
                price,
                stock,
                createdAt,
                updatedAt
        );
    }
    public static Product create(
            String name,
            String description,
            String imageUrl,
            Money price,
            int stock
    ) {
        Instant now = Instant.now();

        return new Product(
                ProductId.generate(),
                name,
                description,
                imageUrl,
                price,
                stock,
                now,
                now
        );
    }


    public void update(
            String name,
            String description,
            String imageUrl,
            Money price,
            int stock
    ) {
        this.name = validateName(name);
        this.description = description;
        this.imageUrl = imageUrl;
        this.price = Objects.requireNonNull(price);
        this.stock = validateStock(stock);
        this.updatedAt = Instant.now();
    }

    public void increaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Stock increase quantity must be positive"
            );
        }

        this.stock += quantity;
        this.updatedAt = Instant.now();
    }

    public void decreaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Stock decrease quantity must be positive"
            );
        }

        if (quantity > this.stock) {
            throw new IllegalStateException(
                    "Insufficient stock"
            );
        }

        this.stock -= quantity;
        this.updatedAt = Instant.now();
    }

    private static String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Product name cannot be blank"
            );
        }

        if (name.length() > 255) {
            throw new IllegalArgumentException(
                    "Product name cannot exceed 255 characters"
            );
        }

        return name.trim();
    }

    private static int validateStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException(
                    "Stock cannot be negative"
            );
        }

        return stock;
    }

    public ProductId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public Money getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
