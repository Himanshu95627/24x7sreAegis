package aegis.sre.orders.core;

import aegis.sre.orders.core.CheckoutService.CheckoutResult;
import aegis.sre.orders.core.CheckoutService.OrderLine;
import aegis.sre.orders.core.domain.models.Order;
import aegis.sre.orders.core.domain.models.OrderStatus;
import aegis.sre.orders.core.domain.models.PaymentOutcome;
import aegis.sre.orders.core.port.CatalogGateway;
import aegis.sre.orders.core.port.CatalogGateway.CatalogProduct;
import aegis.sre.orders.core.port.InsufficientStockException;
import aegis.sre.orders.core.port.OrderRepository;
import aegis.sre.orders.core.port.PaymentGateway;
import aegis.sre.orders.core.port.PaymentGateway.PaymentView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CheckoutServiceTest {

    private static final UUID PRODUCT = UUID.randomUUID();
    private static final UUID PAYMENT = UUID.randomUUID();

    private final CatalogGateway catalog = mock(CatalogGateway.class);
    private final PaymentGateway payments = mock(PaymentGateway.class);
    private final InMemoryOrders repository = new InMemoryOrders();
    private OrderApplicationService orders;
    private CheckoutService checkout;

    @BeforeEach
    void setUp() {
        orders = new OrderApplicationService(repository);
        checkout = new CheckoutService(orders, catalog, payments);
        when(catalog.findProduct(PRODUCT)).thenReturn(Optional.of(
                new CatalogProduct(PRODUCT, "Mouse", new BigDecimal("10.50"), "INR", 5)
        ));
    }

    @Test
    void pricesOrderFromCatalog() {
        Order order = place(2);

        assertEquals(new BigDecimal("21.00"), order.getTotalAmount());
        assertEquals("Mouse", order.getItems().get(0).getProductName());
        assertEquals(OrderStatus.CREATED, order.getStatus());
    }

    @Test
    void rejectsUnknownProductAndWrongCurrency() {
        assertThrows(IllegalArgumentException.class, () -> checkout.placeOrder(
                "c1", "INR", List.of(new OrderLine(UUID.randomUUID(), 1))));
        assertThrows(IllegalArgumentException.class, () -> checkout.placeOrder(
                "c1", "USD", List.of(new OrderLine(PRODUCT, 1))));
    }

    @Test
    void placingReservesStockAndCancellingReleasesIt() {
        Order order = checkout.placeOrder("c1", "INR", List.of(
                new OrderLine(PRODUCT, 1), new OrderLine(PRODUCT, 2)));
        verify(catalog).reserveStock(order.getId(), Map.of(PRODUCT, 3));

        assertEquals(OrderStatus.CANCELLED, checkout.cancel(order.getId()).getStatus());
        verify(catalog).releaseStock(order.getId());
    }

    @Test
    void orderIsCancelledWhenStockCannotBeReserved() {
        doThrow(new InsufficientStockException("Insufficient stock"))
                .when(catalog).reserveStock(any(), any());

        assertThrows(InsufficientStockException.class, () -> place(1));
        Order order = repository.store.values().iterator().next();
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        verify(catalog).releaseStock(order.getId());
    }

    @Test
    void successfulPaymentConfirmsOrder() {
        Order order = place(1);
        existingPayment("CREATED");
        when(payments.authorize(PAYMENT, PaymentOutcome.SUCCESS)).thenReturn(view("AUTHORIZED"));
        when(payments.capture(PAYMENT)).thenReturn(view("CAPTURED"));

        assertEquals(OrderStatus.CONFIRMED, pay(order, PaymentOutcome.SUCCESS));
    }

    @Test
    void declinedPaymentCanBeRetried() {
        Order order = place(1);
        existingPayment("CREATED");
        when(payments.authorize(PAYMENT, PaymentOutcome.DECLINED)).thenReturn(view("FAILED"));
        assertEquals(OrderStatus.PAYMENT_FAILED, pay(order, PaymentOutcome.DECLINED));

        existingPayment("FAILED");
        when(payments.authorize(PAYMENT, PaymentOutcome.SUCCESS)).thenReturn(view("AUTHORIZED"));
        when(payments.capture(PAYMENT)).thenReturn(view("CAPTURED"));
        assertEquals(OrderStatus.CONFIRMED, pay(order, PaymentOutcome.SUCCESS));
    }

    @Test
    void timeoutStaysPendingThenReconcilesWithoutChargingAgain() {
        Order order = place(1);
        existingPayment("CREATED");
        when(payments.authorize(PAYMENT, PaymentOutcome.TIMEOUT)).thenReturn(view("UNKNOWN"));
        assertEquals(OrderStatus.PENDING_PAYMENT, pay(order, PaymentOutcome.TIMEOUT));
        assertThrows(IllegalStateException.class, () -> orders.cancelOrder(order.getId()));

        existingPayment("UNKNOWN");
        when(payments.reconcile(PAYMENT)).thenReturn(view("AUTHORIZED"));
        when(payments.capture(PAYMENT)).thenReturn(view("CAPTURED"));
        assertEquals(OrderStatus.CONFIRMED, pay(order, PaymentOutcome.SUCCESS));
        verify(payments, never()).authorize(PAYMENT, PaymentOutcome.SUCCESS);
    }

    @Test
    void payingConfirmedOrderAgainDoesNotCharge() {
        Order order = place(1);
        existingPayment("CAPTURED");

        assertEquals(OrderStatus.CONFIRMED, pay(order, PaymentOutcome.SUCCESS));
        assertEquals(OrderStatus.CONFIRMED, pay(order, PaymentOutcome.SUCCESS));
        verify(payments, never()).authorize(any(), any());
        verify(payments, never()).capture(any());
    }

    @Test
    void cancelledOrderCannotBePaid() {
        Order order = place(1);
        orders.cancelOrder(order.getId());

        assertThrows(IllegalStateException.class, () -> pay(order, PaymentOutcome.SUCCESS));
        verify(payments, never()).getOrCreate(any(), any(), any());
    }

    private Order place(int quantity) {
        return checkout.placeOrder("c1", "INR", List.of(new OrderLine(PRODUCT, quantity)));
    }

    private OrderStatus pay(Order order, PaymentOutcome outcome) {
        CheckoutResult result = checkout.pay(order.getId(), outcome);
        return result.order().getStatus();
    }

    private void existingPayment(String status) {
        when(payments.getOrCreate(any(), any(), any())).thenReturn(view(status));
    }

    private static PaymentView view(String status) {
        return new PaymentView(PAYMENT, status);
    }

    private static class InMemoryOrders implements OrderRepository {
        private final Map<UUID, Order> store = new HashMap<>();

        @Override
        public Order save(Order order) {
            store.put(order.getId(), order);
            return order;
        }

        @Override
        public Optional<Order> findById(UUID orderId) {
            return Optional.ofNullable(store.get(orderId));
        }
    }
}
