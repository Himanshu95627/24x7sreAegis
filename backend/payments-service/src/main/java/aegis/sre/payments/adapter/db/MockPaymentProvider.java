package aegis.sre.payments.adapter.db;


import aegis.sre.payments.core.domain.models.PaymentProviderOutcome;
import aegis.sre.payments.core.port.PaymentProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class MockPaymentProvider
        implements PaymentProvider {

    private static final Logger log =
            LoggerFactory.getLogger(
                    MockPaymentProvider.class
            );

    @Override
    public AuthorizationResult authorize(
            UUID paymentId,
            BigDecimal amount,
            String currency,
            PaymentProviderOutcome outcome
    ) {

        log.info(
                "event=PAYMENT_PROVIDER_AUTHORIZATION_REQUEST paymentId={} outcome={} amount={} currency={}",
                paymentId,
                outcome,
                amount,
                currency
        );

        return switch (outcome) {

            case SUCCESS -> {
                String reference =
                        "MOCK-AUTH-" +
                        UUID.randomUUID();

                log.info(
                        "event=PAYMENT_PROVIDER_AUTHORIZATION_SUCCESS paymentId={} providerReference={}",
                        paymentId,
                        reference
                );

                yield new AuthorizationResult(
                        true,
                        false,
                        reference,
                        null
                );
            }

            case TIMEOUT -> {

                log.warn(
                        "event=PAYMENT_PROVIDER_TIMEOUT paymentId={}",
                        paymentId
                );

                yield new AuthorizationResult(
                        false,
                        true,
                        null,
                        "Provider timeout"
                );
            }

            case DECLINED -> {

                log.warn(
                        "event=PAYMENT_PROVIDER_DECLINED paymentId={}",
                        paymentId
                );

                yield new AuthorizationResult(
                        false,
                        false,
                        null,
                        "Payment declined by provider"
                );
            }

            case PROVIDER_500 -> {

                log.error(
                        "event=PAYMENT_PROVIDER_ERROR paymentId={}",
                        paymentId
                );

                yield new AuthorizationResult(
                        false,
                        false,
                        null,
                        "Provider internal error"
                );
            }

            case DUPLICATE_CALLBACK -> {

                String reference =
                        "MOCK-AUTH-" +
                        UUID.randomUUID();

                log.info(
                        "event=PAYMENT_PROVIDER_DUPLICATE_CALLBACK_SIMULATION paymentId={}",
                        paymentId
                );

                yield new AuthorizationResult(
                        true,
                        false,
                        reference,
                        null
                );
            }
        };
    }

    /**
     * Simulates the dangerous case: the authorization went through and only
     * the response was lost.
     */
    @Override
    public AuthorizationResult lookupAuthorization(UUID paymentId) {
        String reference = "MOCK-AUTH-" + paymentId;
        log.info(
                "event=PAYMENT_PROVIDER_LOOKUP paymentId={} providerReference={}",
                paymentId,
                reference
        );
        return new AuthorizationResult(true, false, reference, null);
    }

    @Override
    public void capture(
            String providerReference
    ) {

        log.info(
                "event=PAYMENT_PROVIDER_CAPTURE providerReference={}",
                providerReference
        );
    }

    @Override
    public void refund(
            String providerReference
    ) {

        log.info(
                "event=PAYMENT_PROVIDER_REFUND providerReference={}",
                providerReference
        );
    }
}