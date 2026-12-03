package aegis.sre.payments.core.models;


import aegis.sre.payments.core.domain.models.Payment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResult(
        UUID id,
        UUID orderId,
        BigDecimal amount,
        String currency,
        String status,
        String providerReference,
        Instant createdAt,
        Instant updatedAt
) {

    public static PaymentResult from(Payment payment) {

        return new PaymentResult(
                payment.getId(),
                payment.getOrderId(),
                payment.getAmount().amount(),
                payment.getAmount().currency().name(),
                payment.getStatus().name(),
                payment.getProviderReference(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }
}