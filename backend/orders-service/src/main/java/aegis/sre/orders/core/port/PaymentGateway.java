package aegis.sre.orders.core.port;

import aegis.sre.orders.core.domain.models.PaymentOutcome;

import java.math.BigDecimal;
import java.util.UUID;

public interface PaymentGateway {

    /**
     * Returns the order's payment, creating it on first use.
     * There is exactly one payment per order, so calling this again is safe.
     */
    PaymentView getOrCreate(UUID orderId, BigDecimal amount, String currency);

    PaymentView authorize(UUID paymentId, PaymentOutcome outcome);

    /** Asks the provider what really happened to a timed-out authorization. */
    PaymentView reconcile(UUID paymentId);

    PaymentView capture(UUID paymentId);

    /** Status is kept as text so new payment states do not break this client. */
    record PaymentView(UUID id, String status) {
    }
}
