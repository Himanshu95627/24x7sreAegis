package aegis.sre.payments.adapter.db;

import aegis.sre.payments.core.domain.models.Money;
import aegis.sre.payments.core.domain.models.Payment;
import aegis.sre.payments.core.domain.models.PaymentAttempt;
import aegis.sre.payments.core.port.PaymentRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class PaymentRepositoryAdapter
        implements PaymentRepository {

    private final PaymentJpaRepository paymentRepository;
    private final PaymentAttemptJpaRepository attemptRepository;

    public PaymentRepositoryAdapter(
            PaymentJpaRepository paymentRepository,
            PaymentAttemptJpaRepository attemptRepository
    ) {
        this.paymentRepository = paymentRepository;
        this.attemptRepository = attemptRepository;
    }

    @Override
    public Payment save(Payment payment) {

        PaymentEntity entity = new PaymentEntity(
                payment.getId(),
                payment.getOrderId(),
                payment.getAmount().amount(),
                payment.getAmount().currency(),
                payment.getIdempotencyKey(),
                payment.getStatus(),
                payment.getProviderReference(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );

        paymentRepository.save(entity);

        attemptRepository.deleteAll(
                attemptRepository.findByPaymentId(
                        payment.getId()
                )
        );

        payment.getAttempts()
                .forEach(attempt ->
                        attemptRepository.save(
                                new PaymentAttemptEntity(
                                        attempt.getId(),
                                        payment.getId(),
                                        attempt.getStatus(),
                                        attempt.getRequestedOutcome(),
                                        attempt.getProviderReference(),
                                        attempt.getFailureReason(),
                                        attempt.getCreatedAt(),
                                        attempt.getUpdatedAt()
                                )
                        )
                );

        return payment;
    }

    @Override
    public Optional<Payment> findById(UUID id) {

        return paymentRepository
                .findById(id)
                .map(this::toDomain);
    }

    @Override
    public Optional<Payment> findByIdempotencyKey(
            String idempotencyKey
    ) {

        return paymentRepository
                .findByIdempotencyKey(idempotencyKey)
                .map(this::toDomain);
    }

    private Payment toDomain(
            PaymentEntity entity
    ) {

        List<PaymentAttempt> attempts =
                attemptRepository
                        .findByPaymentId(entity.getId())
                        .stream()
                        .map(this::attemptToDomain)
                        .toList();

        return Payment.reconstitute(
                entity.getId(),
                entity.getOrderId(),
                Money.of(
                        entity.getAmount(),
                        entity.getCurrency()
                ),
                entity.getIdempotencyKey(),
                entity.getStatus(),
                entity.getProviderReference(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                attempts
        );
    }

    private PaymentAttempt attemptToDomain(
            PaymentAttemptEntity entity
    ) {

        PaymentAttempt attempt =
                PaymentAttempt.initiate(
                        entity.getRequestedOutcome()
                );

        if (entity.getStatus().name().equals("SUCCESS")) {
            attempt.markSuccessful(
                    entity.getProviderReference()
            );
        } else if (entity.getStatus().name().equals("TIMEOUT")) {
            attempt.markTimeout(
                    entity.getFailureReason()
            );
        } else if (entity.getStatus().name().equals("FAILED")) {
            attempt.markFailed(
                    entity.getFailureReason()
            );
        }

        return attempt;
    }
}