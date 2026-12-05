package aegis.sre.payments.core.domain.models;

import java.time.Instant;
import java.util.UUID;

public final class PaymentAttempt {

    private final UUID id;
    private final PaymentProviderOutcome requestedOutcome;

    private PaymentAttemptStatus status;
    private String providerReference;
    private String failureReason;
    private final PaymentOperation operation;
    private final Instant createdAt;
    private Instant updatedAt;

    private PaymentAttempt(
            UUID id,
            PaymentAttemptStatus status,
            PaymentProviderOutcome requestedOutcome,
            String providerReference,
            String failureReason,
            PaymentOperation operation, Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.status = status;
        this.requestedOutcome = requestedOutcome;
        this.providerReference = providerReference;
        this.failureReason = failureReason;
        this.operation = operation;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }


    public static PaymentAttempt initiate(
            PaymentProviderOutcome requestedOutcome,
            PaymentOperation operation
    ) {
        Instant now = Instant.now();

        return new PaymentAttempt(
                UUID.randomUUID(),
                PaymentAttemptStatus.INITIATED,
                requestedOutcome,
                null,
                null,
                operation,
                now,
                now
        );
    }

    public void markSuccessful(String providerReference) {
        this.status = PaymentAttemptStatus.SUCCESS;
        this.providerReference = providerReference;
        this.updatedAt = Instant.now();
    }

    public void markFailed(String reason) {
        this.status = PaymentAttemptStatus.FAILED;
        this.failureReason = reason;
        this.updatedAt = Instant.now();
    }

    public void markTimeout(String reason) {
        this.status = PaymentAttemptStatus.TIMEOUT;
        this.failureReason = reason;
        this.updatedAt = Instant.now();
    }

    public static PaymentAttempt reconstitute(
            UUID id,
            PaymentAttemptStatus status,
            PaymentProviderOutcome requestedOutcome,
            String providerReference,
            String failureReason,
            PaymentOperation operation,
            Instant createdAt,
            Instant updatedAt
    ) {
        return new PaymentAttempt(
                id,
                status,
                requestedOutcome,
                providerReference,
                failureReason,
                operation, createdAt,
                updatedAt
        );
    }


    public UUID getId() {
        return id;
    }

    public PaymentAttemptStatus getStatus() {
        return status;
    }

    public PaymentProviderOutcome getRequestedOutcome() {
        return requestedOutcome;
    }

    public String getProviderReference() {
        return providerReference;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
    public PaymentOperation getOperation(){return operation;}
}