package aegis.sre.payments.core.domain.models;


import aegis.sre.payments.core.domain.exceptions.InvalidPaymentStateException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class Payment {

    private final UUID id;
    private final UUID orderId;
    private final Money amount;
    private final String idempotencyKey;

    private PaymentStatus status;

    private String providerReference;

    private final Instant createdAt;
    private Instant updatedAt;

    private final List<PaymentAttempt> attempts;

    private Payment(
            UUID id,
            UUID orderId,
            Money amount,
            String idempotencyKey,
            PaymentStatus status,
            String providerReference,
            Instant createdAt,
            Instant updatedAt,
            List<PaymentAttempt> attempts
    ) {
        this.id = Objects.requireNonNull(id);
        this.orderId = Objects.requireNonNull(orderId);
        this.amount = Objects.requireNonNull(amount);
        this.idempotencyKey = Objects.requireNonNull(idempotencyKey);
        this.status = Objects.requireNonNull(status);
        this.providerReference = providerReference;
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
        this.attempts = new ArrayList<>(attempts);
    }

    public static Payment create(
            UUID orderId,
            Money amount,
            String idempotencyKey
    ) {
        Instant now = Instant.now();

        return new Payment(
                UUID.randomUUID(),
                orderId,
                amount,
                idempotencyKey,
                PaymentStatus.CREATED,
                null,
                now,
                now,
                List.of()
        );
    }

    public static Payment reconstitute(
            UUID id,
            UUID orderId,
            Money amount,
            String idempotencyKey,
            PaymentStatus status,
            String providerReference,
            Instant createdAt,
            Instant updatedAt,
            List<PaymentAttempt> attempts
    ) {
        return new Payment(
                id,
                orderId,
                amount,
                idempotencyKey,
                status,
                providerReference,
                createdAt,
                updatedAt,
                attempts
        );
    }

    public PaymentAttempt startAuthorization(
            PaymentProviderOutcome outcome
    ) {
        if (status != PaymentStatus.CREATED &&
                status != PaymentStatus.FAILED) {

            throw new InvalidPaymentStateException(
                    "Payment cannot be authorized from state " + status
            );
        }

        status = PaymentStatus.AUTHORIZATION_IN_PROGRESS;
        updatedAt = Instant.now();

        PaymentAttempt attempt =
                PaymentAttempt.initiate(outcome,PaymentOperation.AUTHORIZE);

        attempts.add(attempt);

        return attempt;
    }

    public void authorize(
            PaymentAttempt attempt,
            String providerReference
    ) {
        if (status != PaymentStatus.AUTHORIZATION_IN_PROGRESS) {
            throw new InvalidPaymentStateException(
                    "Payment is not awaiting authorization"
            );
        }

        attempt.markSuccessful(providerReference);

        this.providerReference = providerReference;
        this.status = PaymentStatus.AUTHORIZED;
        this.updatedAt = Instant.now();
    }

    public void authorizationFailed(
            PaymentAttempt attempt,
            String reason
    ) {
        if (status != PaymentStatus.AUTHORIZATION_IN_PROGRESS) {
            throw new InvalidPaymentStateException(
                    "Payment is not awaiting authorization"
            );
        }

        attempt.markFailed(reason);

        this.status = PaymentStatus.FAILED;
        this.updatedAt = Instant.now();
    }

    public void authorizationTimedOut(
            PaymentAttempt attempt,
            String reason
    ) {
        if (status != PaymentStatus.AUTHORIZATION_IN_PROGRESS) {
            throw new InvalidPaymentStateException(
                    "Payment is not awaiting authorization"
            );
        }

        attempt.markTimeout(reason);

        // The provider may have authorized it, so it must be reconciled, not retried.
        this.status = PaymentStatus.UNKNOWN;
        this.updatedAt = Instant.now();
    }

    /** Returns a timed-out authorization to in-progress so it can be settled. */
    public PaymentAttempt startReconciliation() {
        if (status != PaymentStatus.UNKNOWN) {
            throw new InvalidPaymentStateException(
                    "Payment cannot be reconciled from state " + status
            );
        }
        status = PaymentStatus.AUTHORIZATION_IN_PROGRESS;
        updatedAt = Instant.now();
        return attempts.stream()
                .filter(a -> a.getStatus() == PaymentAttemptStatus.TIMEOUT)
                .max(Comparator.comparing(PaymentAttempt::getCreatedAt))
                .orElseThrow(() -> new InvalidPaymentStateException(
                        "Payment has no timed-out attempt to reconcile"
                ));
    }

    public void startCapture() {

        if (status != PaymentStatus.AUTHORIZED) {
            throw new InvalidPaymentStateException(
                    "Payment cannot be captured from state " + status
            );
        }

        status = PaymentStatus.CAPTURE_IN_PROGRESS;
        updatedAt = Instant.now();
    }

    public void capture() {

        if (status != PaymentStatus.CAPTURE_IN_PROGRESS) {
            throw new InvalidPaymentStateException(
                    "Payment is not awaiting capture"
            );
        }

        status = PaymentStatus.CAPTURED;
        updatedAt = Instant.now();
    }

    public void startRefund() {

        if (status != PaymentStatus.CAPTURED) {
            throw new InvalidPaymentStateException(
                    "Only captured payments can be refunded"
            );
        }

        status = PaymentStatus.REFUND_IN_PROGRESS;
        updatedAt = Instant.now();
    }

    public void refund() {

        if (status != PaymentStatus.REFUND_IN_PROGRESS) {
            throw new InvalidPaymentStateException(
                    "Payment is not awaiting refund"
            );
        }

        status = PaymentStatus.REFUNDED;
        updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public Money getAmount() {
        return amount;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getProviderReference() {
        return providerReference;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public List<PaymentAttempt> getAttempts() {
        return Collections.unmodifiableList(attempts);
    }
}