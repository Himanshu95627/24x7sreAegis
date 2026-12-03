package aegis.sre.payments.resource;

import aegis.sre.payments.core.domain.models.PaymentProviderOutcome;
import jakarta.validation.constraints.NotNull;

public record AuthorizePaymentRequest(

        @NotNull(message = "Provider outcome is required")
        PaymentProviderOutcome outcome
) {
}