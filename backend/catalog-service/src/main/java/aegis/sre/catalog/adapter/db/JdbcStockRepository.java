package aegis.sre.catalog.adapter.db;

import aegis.sre.catalog.core.port.StockRepository;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/** Plain SQL, so every stock change is a single atomic UPDATE. */
@Component
public class JdbcStockRepository implements StockRepository {

    private final JdbcClient jdbc;

    public JdbcStockRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean createReservation(UUID orderId, boolean released) {
        return jdbc.sql("""
                        INSERT INTO catalog_service.stock_reservations (order_id, status)
                        VALUES (?, ?)
                        ON CONFLICT (order_id) DO NOTHING
                        """)
                .params(orderId, released ? "RELEASED" : "RESERVED")
                .update() == 1;
    }

    @Override
    public boolean lockIsReserved(UUID orderId) {
        return jdbc.sql("""
                        SELECT status FROM catalog_service.stock_reservations
                        WHERE order_id = ?
                        FOR UPDATE
                        """)
                .param(orderId)
                .query(String.class)
                .single()
                .equals("RESERVED");
    }

    @Override
    public void markReleased(UUID orderId) {
        jdbc.sql("""
                        UPDATE catalog_service.stock_reservations
                        SET status = 'RELEASED', updated_at = CURRENT_TIMESTAMP
                        WHERE order_id = ?
                        """)
                .param(orderId)
                .update();
    }

    @Override
    public void addItem(UUID orderId, UUID productId, int quantity) {
        jdbc.sql("""
                        INSERT INTO catalog_service.stock_reservation_items
                            (order_id, product_id, quantity)
                        VALUES (?, ?, ?)
                        """)
                .params(orderId, productId, quantity)
                .update();
    }

    @Override
    public Map<UUID, Integer> findItems(UUID orderId) {
        Map<UUID, Integer> items = new TreeMap<>();
        jdbc.sql("""
                        SELECT product_id, quantity
                        FROM catalog_service.stock_reservation_items
                        WHERE order_id = ?
                        """)
                .param(orderId)
                .query(row -> {
                    items.put(
                            row.getObject("product_id", UUID.class),
                            row.getInt("quantity")
                    );
                });
        return items;
    }

    @Override
    public boolean takeStock(UUID productId, int quantity) {
        return jdbc.sql("""
                        UPDATE catalog_service.products
                        SET stock = stock - :quantity, updated_at = CURRENT_TIMESTAMP
                        WHERE id = :id AND stock >= :quantity
                        """)
                .param("id", productId)
                .param("quantity", quantity)
                .update() == 1;
    }

    @Override
    public void returnStock(UUID productId, int quantity) {
        jdbc.sql("""
                        UPDATE catalog_service.products
                        SET stock = stock + :quantity, updated_at = CURRENT_TIMESTAMP
                        WHERE id = :id
                        """)
                .param("id", productId)
                .param("quantity", quantity)
                .update();
    }
}
