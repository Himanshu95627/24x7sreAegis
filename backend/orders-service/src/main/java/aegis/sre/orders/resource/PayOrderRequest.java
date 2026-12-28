package aegis.sre.orders.resource;

import aegis.sre.orders.core.domain.models.PaymentOutcome;

/** Outcome is optional and only drives the mock provider; default SUCCESS. */
public record PayOrderRequest(PaymentOutcome outcome) {
}
