package aegis.sre.catalog.core.port;

import java.util.Map;
import java.util.UUID;

public interface StockRepository {

    /**
     * Records the reservation if the order has none yet.
     * Returns false if the order already has one, reserved or released.
     */
    boolean createReservation(UUID orderId, boolean released);

    /** Locks the order's reservation; true if its stock is still held. */
    boolean lockIsReserved(UUID orderId);

    void markReleased(UUID orderId);

    void addItem(UUID orderId, UUID productId, int quantity);

    Map<UUID, Integer> findItems(UUID orderId);

    /** Takes stock in one step; false if there is not enough. */
    boolean takeStock(UUID productId, int quantity);

    void returnStock(UUID productId, int quantity);
}
