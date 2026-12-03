package aegis.sre.payments.resource;


import aegis.sre.payments.core.models.PaymentResult;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID orderId,
        BigDecimal amount,
        String currency,
        String status,
        String providerReference,
        Instant createdAt,
        Instant updatedAt
) {

    public static PaymentResponse from(
            PaymentResult result
    ) {

        return new PaymentResponse(
                result.id(),
                result.orderId(),
                result.amount(),
                result.currency(),
                result.status(),
                result.providerReference(),
                result.createdAt(),
                result.updatedAt()
        );
    }
}