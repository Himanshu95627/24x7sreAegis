package aegis.sre.orders.core.port;

/** Maps to 409, like other illegal order states. */
public class InsufficientStockException extends IllegalStateException {

    public InsufficientStockException(String message) {
        super(message);
    }
}
