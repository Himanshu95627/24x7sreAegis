package aegis.sre.payments.core.domain.models;

import java.math.BigDecimal;
import java.util.Objects;

public record Money(
        BigDecimal amount,
        Currency currency
) {

    public Money {
        Objects.requireNonNull(amount, "Amount cannot be null");
        Objects.requireNonNull(currency, "Currency cannot be null");

        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }

        amount = amount.setScale(2);
    }
    public static Money of(BigDecimal amount, Currency currency){
        return new Money(amount,currency);
    }

}