package aegis.sre.payments.core.port;


import aegis.sre.payments.core.domain.models.Payment;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository {

    Payment save(Payment payment);

    Optional<Payment> findById(UUID id);

    /** Locks the payment so concurrent requests cannot charge it twice. */
    Optional<Payment> findByIdForUpdate(UUID id);

    Optional<Payment> findByIdempotencyKey(
            String idempotencyKey
    );
}