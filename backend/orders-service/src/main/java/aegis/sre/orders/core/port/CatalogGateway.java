package aegis.sre.orders.core.port;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface CatalogGateway {

    Optional<CatalogProduct> findProduct(UUID productId);

    /**
     * Holds stock for an order. Safe to repeat for the same order.
     *
     * @throws InsufficientStockException if any product is short
     */
    void reserveStock(UUID orderId, Map<UUID, Integer> quantities);

    /** Returns an order's stock. Safe to repeat. */
    void releaseStock(UUID orderId);

    record CatalogProduct(
            UUID id,
            String name,
            BigDecimal price,
            String currency,
            int stock
    ) {
    }
}
