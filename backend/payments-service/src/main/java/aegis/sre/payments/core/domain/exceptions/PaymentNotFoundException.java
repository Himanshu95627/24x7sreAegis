package aegis.sre.payments.core.domain.exceptions;

import java.util.UUID;

public class PaymentNotFoundException
        extends RuntimeException {

    public PaymentNotFoundException(UUID paymentId) {
        super("Payment not found: " + paymentId);
    }
}