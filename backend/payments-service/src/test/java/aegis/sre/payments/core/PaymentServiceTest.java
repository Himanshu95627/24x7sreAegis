package aegis.sre.payments.core;

import aegis.sre.payments.adapter.db.MockPaymentProvider;
import aegis.sre.payments.core.domain.exceptions.IdempotencyConflictException;
import aegis.sre.payments.core.domain.exceptions.InvalidPaymentStateException;
import aegis.sre.payments.core.domain.models.Currency;
import aegis.sre.payments.core.domain.models.Payment;
import aegis.sre.payments.core.domain.models.PaymentProviderOutcome;
import aegis.sre.payments.core.models.AuthorizePaymentCommand;
import aegis.sre.payments.core.models.CreatePaymentCommand;
import aegis.sre.payments.core.models.PaymentResult;
import aegis.sre.payments.core.port.PaymentRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentServiceTest {

    private final UUID orderId = UUID.randomUUID();
    private final PaymentService service =
            new PaymentService(new InMemoryPayments(), new MockPaymentProvider());

    @Test
    void sameKeyReturnsSamePaymentButRejectsDifferentAmount() {
        PaymentResult first = create("100.00");

        assertEquals(first.id(), create("100.00").id());
        assertThrows(IdempotencyConflictException.class, () -> create("200.00"));
    }

    @Test
    void timeoutBlocksReauthorizationUntilReconciled() {
        UUID id = create("100.00").id();

        assertEquals("UNKNOWN", authorize(id, PaymentProviderOutcome.TIMEOUT).status());
        assertThrows(InvalidPaymentStateException.class,
                () -> authorize(id, PaymentProviderOutcome.SUCCESS));

        assertEquals("AUTHORIZED", service.reconcilePayment(id).status());
        assertEquals("CAPTURED", service.capturePayment(id).status());
    }

    @Test
    void onlyUnknownPaymentsCanBeReconciled() {
        UUID id = create("100.00").id();
        assertThrows(InvalidPaymentStateException.class, () -> service.reconcilePayment(id));
    }

    @Test
    void declinedPaymentCanBeAuthorizedAgain() {
        UUID id = create("100.00").id();

        assertEquals("FAILED", authorize(id, PaymentProviderOutcome.DECLINED).status());
        assertEquals("AUTHORIZED", authorize(id, PaymentProviderOutcome.SUCCESS).status());
    }

    private PaymentResult create(String amount) {
        return service.createPayment(new CreatePaymentCommand(
                orderId, new BigDecimal(amount), Currency.INR, "key-1"));
    }

    private PaymentResult authorize(UUID id, PaymentProviderOutcome outcome) {
        return service.authorizePayment(id, new AuthorizePaymentCommand(outcome));
    }

    private static class InMemoryPayments implements PaymentRepository {
        private final Map<UUID, Payment> store = new HashMap<>();

        @Override
        public Payment save(Payment payment) {
            store.put(payment.getId(), payment);
            return payment;
        }

        @Override
        public Optional<Payment> findById(UUID id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public Optional<Payment> findByIdForUpdate(UUID id) {
            return findById(id);
        }

        @Override
        public Optional<Payment> findByIdempotencyKey(String key) {
            return store.values().stream()
                    .filter(p -> p.getIdempotencyKey().equals(key))
                    .findFirst();
        }
    }
}
