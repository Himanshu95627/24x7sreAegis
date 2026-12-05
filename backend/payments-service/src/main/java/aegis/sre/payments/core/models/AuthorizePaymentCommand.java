package aegis.sre.payments.core.models;

import aegis.sre.payments.core.domain.models.PaymentProviderOutcome;
public record AuthorizePaymentCommand(
        PaymentProviderOutcome outcome
) {
}