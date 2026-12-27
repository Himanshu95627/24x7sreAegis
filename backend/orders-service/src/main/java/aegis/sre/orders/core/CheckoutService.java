package aegis.sre.orders.core;

import aegis.sre.orders.core.domain.models.Order;
import aegis.sre.orders.core.domain.models.OrderItem;
import aegis.sre.orders.core.domain.models.OrderStatus;
import aegis.sre.orders.core.domain.models.PaymentOutcome;
import aegis.sre.orders.core.port.CatalogGateway;
import aegis.sre.orders.core.port.CatalogGateway.CatalogProduct;
import aegis.sre.orders.core.port.PaymentGateway;
import aegis.sre.orders.core.port.PaymentGateway.PaymentView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Coordinates checkout across the catalog, orders and payments services.
 *
 * Deliberately not transactional: no database transaction is held open during
 * remote calls. Each order change commits on its own, and pay() can be called
 * again after any failure to resume from the payment's current state.
 */
@Service
public class CheckoutService {

    private static final Logger log =
            LoggerFactory.getLogger(CheckoutService.class);

    private final OrderApplicationService orderService;
    private final CatalogGateway catalog;
    private final PaymentGateway payments;

    public CheckoutService(
            OrderApplicationService orderService,
            CatalogGateway catalog,
            PaymentGateway payments
    ) {
        this.orderService = orderService;
        this.catalog = catalog;
        this.payments = payments;
    }

    public Order placeOrder(
            String customerId,
            String currency,
            List<OrderLine> lines
    ) {
        List<OrderItem> items = lines.stream()
                .map(line -> toItem(line, currency))
                .toList();

        BigDecimal total = items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (total.signum() == 0) {
            throw new IllegalArgumentException(
                    "Order total must be greater than zero"
            );
        }

        Order order = orderService.createOrder(customerId, currency, items);
        try {
            reserveStock(order);
        } catch (RuntimeException exception) {
            cancel(order.getId());
            throw exception;
        }
        return order;
    }

    public Order cancel(UUID orderId) {
        Order order = orderService.cancelOrder(orderId);
        try {
            catalog.releaseStock(orderId);
        } catch (RuntimeException exception) {
            // The order is cancelled either way. Cancelling again retries this.
            log.error("event=STOCK_RELEASE_FAILED orderId={}", orderId, exception);
        }
        return order;
    }

    public CheckoutResult pay(UUID orderId, PaymentOutcome outcome) {
        Order order = orderService.getOrder(orderId);
        if (order.getStatus() == OrderStatus.CREATED
                || order.getStatus() == OrderStatus.PAYMENT_FAILED) {
            // Normally already held since the order was placed. This covers
            // orders whose reservation was interrupted.
            reserveStock(order);
        }
        order = orderService.beginPayment(orderId);

        PaymentView payment = payments.getOrCreate(
                orderId,
                order.getTotalAmount(),
                order.getCurrency()
        );

        payment = switch (payment.status()) {
            case "CREATED", "FAILED" ->
                    payments.authorize(payment.id(), outcome);
            case "UNKNOWN" -> payments.reconcile(payment.id());
            default -> payment;
        };

        if ("AUTHORIZED".equals(payment.status())) {
            payment = payments.capture(payment.id());
        }

        Order settled = switch (payment.status()) {
            case "CAPTURED" -> orderService.confirmPaid(orderId);
            case "FAILED" -> orderService.markPaymentFailed(orderId);
            // Outcome not known yet: stay PENDING_PAYMENT until retried.
            default -> orderService.getOrder(orderId);
        };

        log.info(
                "event=CHECKOUT_PAYMENT_PROCESSED orderId={} paymentId={} paymentStatus={} orderStatus={}",
                orderId,
                payment.id(),
                payment.status(),
                settled.getStatus()
        );

        return new CheckoutResult(settled, payment);
    }

    private void reserveStock(Order order) {
        catalog.reserveStock(
                order.getId(),
                order.getItems().stream().collect(Collectors.toMap(
                        OrderItem::getProductId,
                        OrderItem::getQuantity,
                        Integer::sum
                ))
        );
    }

    private OrderItem toItem(OrderLine line, String currency) {
        CatalogProduct product = catalog.findProduct(line.productId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Product not found: " + line.productId()
                ));

        if (!product.currency().equals(currency)) {
            throw new IllegalArgumentException(
                    "Product " + product.id() + " is priced in "
                            + product.currency() + ", not " + currency
            );
        }

        return OrderItem.create(
                product.id(),
                product.name(),
                line.quantity(),
                product.price()
        );
    }

    public record OrderLine(UUID productId, int quantity) {
    }

    public record CheckoutResult(Order order, PaymentView payment) {
    }
}
