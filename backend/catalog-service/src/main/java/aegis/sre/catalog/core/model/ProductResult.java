package aegis.sre.catalog.core.model;


import aegis.sre.catalog.core.domain.model.Product;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductResult(
        UUID id,
        String name,
        String description,
        String imageUrl,
        BigDecimal price,
        String currency,
        int stock,
        Instant createdAt,
        Instant updatedAt
) {

    public static ProductResult from(Product product) {
        return new ProductResult(
                product.getId().value(),
                product.getName(),
                product.getDescription(),
                product.getImageUrl(),
                product.getPrice().amount(),
                product.getPrice().currency().name(),
                product.getStock(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}