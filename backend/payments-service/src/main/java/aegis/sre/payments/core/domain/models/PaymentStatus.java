package aegis.sre.payments.core.domain.models;

public enum PaymentStatus {

    CREATED,
    AUTHORIZATION_IN_PROGRESS,
    AUTHORIZED,
    CAPTURE_IN_PROGRESS,
    CAPTURED,
    FAILED,
    REFUND_IN_PROGRESS,
    REFUNDED
}