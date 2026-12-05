package aegis.sre.payments.adapter.db;


import aegis.sre.payments.core.domain.models.PaymentAttemptStatus;
import aegis.sre.payments.core.domain.models.PaymentOperation;
import aegis.sre.payments.core.domain.models.PaymentProviderOutcome;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payment_attempts")
public class PaymentAttemptEntity {

    @Id
    private UUID id;

    @Column(name = "payment_id", nullable = false)
    private UUID paymentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PaymentAttemptStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "requested_outcome", nullable = false, length = 30)
    private PaymentProviderOutcome requestedOutcome;

    @Column(name = "provider_reference")
    private String providerReference;

    @Column(name = "failure_reason")
    private String failureReason;

    @Column(name = "operation")
    @Enumerated(EnumType.STRING)
    private PaymentOperation operation;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected PaymentAttemptEntity() {
    }

    public PaymentAttemptEntity(
            UUID id,
            UUID paymentId,
            PaymentAttemptStatus status,
            PaymentProviderOutcome requestedOutcome,
            String providerReference,
            String failureReason,
            PaymentOperation operation,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.paymentId = paymentId;
        this.status = status;
        this.requestedOutcome = requestedOutcome;
        this.providerReference = providerReference;
        this.failureReason = failureReason;
        this.operation = operation;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getPaymentId() {
        return paymentId;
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