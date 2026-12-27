package aegis.sre.catalog.core.servce;

import aegis.sre.catalog.core.domain.exception.StockConflictException;
import aegis.sre.catalog.core.port.StockRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/** Holds stock for orders. Both operations are safe to repeat. */
@Service
@Transactional
public class StockService {

    private static final Logger log =
            LoggerFactory.getLogger(StockService.class);

    private final StockRepository stock;

    public StockService(StockRepository stock) {
        this.stock = stock;
    }

    /** All or nothing: if any product is short, the whole reservation rolls back. */
    public void reserve(UUID orderId, Map<UUID, Integer> quantities) {
        if (!stock.createReservation(orderId, false)) {
            if (stock.lockIsReserved(orderId)) {
                return;
            }
            throw new StockConflictException(
                    "Stock for this order was already released"
            );
        }

        // Fixed order, so two overlapping orders cannot deadlock.
        new TreeMap<>(quantities).forEach((productId, quantity) -> {
            if (!stock.takeStock(productId, quantity)) {
                log.warn(
                        "event=STOCK_INSUFFICIENT orderId={} productId={} requested={}",
                        orderId,
                        productId,
                        quantity
                );
                throw new StockConflictException(
                        "Insufficient stock for product " + productId
                );
            }
            stock.addItem(orderId, productId, quantity);
        });

        log.info(
                "event=STOCK_RESERVED orderId={} products={}",
                orderId,
                quantities.size()
        );
    }

    public void release(UUID orderId) {
        // Nothing reserved yet: remember the release so a late reserve is refused.
        if (stock.createReservation(orderId, true)
                || !stock.lockIsReserved(orderId)) {
            return;
        }
        stock.findItems(orderId).forEach(stock::returnStock);
        stock.markReleased(orderId);
        log.info("event=STOCK_RELEASED orderId={}", orderId);
    }
}
