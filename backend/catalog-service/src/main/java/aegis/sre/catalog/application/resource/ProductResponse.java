package aegis.sre.catalog.application.resource;


import aegis.sre.catalog.core.model.ProductResult;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductResponse(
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

    public static ProductResponse from(ProductResult result) {
        return new ProductResponse(
                result.id(),
                result.name(),
                result.description(),
                result.imageUrl(),
                result.price(),
                result.currency(),
                result.stock(),
                result.createdAt(),
                result.updatedAt()
        );
    }
}