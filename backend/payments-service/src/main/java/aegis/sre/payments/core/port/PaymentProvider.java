package aegis.sre.payments.core.port;


import aegis.sre.payments.core.domain.models.PaymentProviderOutcome;

import java.math.BigDecimal;
import java.util.UUID;

public interface PaymentProvider {

    AuthorizationResult authorize(
            UUID paymentId,
            BigDecimal amount,
            String currency,
            PaymentProviderOutcome outcome
    );

    void capture(String providerReference);

    void refund(String providerReference);

    record AuthorizationResult(
            boolean successful,
            boolean timeout,
            String providerReference,
            String failureReason
    ) {
    }
}