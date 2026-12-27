package aegis.sre.orders.core.domain.models;

/** Outcome the mock payment provider should simulate. */
public enum PaymentOutcome {
    SUCCESS,
    TIMEOUT,
    DECLINED,
    PROVIDER_500,
    DUPLICATE_CALLBACK
}
