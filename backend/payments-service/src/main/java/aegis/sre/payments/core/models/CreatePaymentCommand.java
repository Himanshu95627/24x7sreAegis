package aegis.sre.payments.core.models;


import aegis.sre.payments.core.domain.models.Currency;

import java.math.BigDecimal;
import java.util.UUID;

public record CreatePaymentCommand(
        UUID orderId,
        BigDecimal amount,
        Currency currency,
        String idempotencyKey
) {
}