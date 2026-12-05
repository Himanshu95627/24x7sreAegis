package aegis.sre.payments.core.domain.exceptions;

public class InvalidPaymentStateException
        extends RuntimeException {

    public InvalidPaymentStateException(String message) {
        super(message);
    }
}