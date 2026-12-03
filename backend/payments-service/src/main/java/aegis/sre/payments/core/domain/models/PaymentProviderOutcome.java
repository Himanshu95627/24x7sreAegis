package aegis.sre.payments.core.domain.models;

public enum PaymentProviderOutcome {

    SUCCESS,
    TIMEOUT,
    DECLINED,
    PROVIDER_500,
    DUPLICATE_CALLBACK
}