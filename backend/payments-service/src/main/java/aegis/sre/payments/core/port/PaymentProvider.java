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

    /** Looks up the real result of an authorization that timed out. */
    AuthorizationResult lookupAuthorization(UUID paymentId);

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