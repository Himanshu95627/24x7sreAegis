package aegis.sre.orders.core;


import aegis.sre.orders.core.domain.models.Order;
import aegis.sre.orders.core.domain.models.OrderItem;
import aegis.sre.orders.core.domain.models.OrderStatus;
import aegis.sre.orders.core.port.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OrderApplicationService {

    private static final Logger log =
            LoggerFactory.getLogger(OrderApplicationService.class);

    private final OrderRepository orderRepository;

    public OrderApplicationService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Order createOrder(
            String customerId,
            String currency,
            List<OrderItem> items
    ) {
        Order order = Order.create(customerId, currency, items);

        Order savedOrder = orderRepository.save(order);

        log.info(
                "event=ORDER_CREATED orderId={} customerId={} itemCount={} total={} currency={}",
                savedOrder.getId(),
                savedOrder.getCustomerId(),
                savedOrder.getItems().size(),
                savedOrder.getTotalAmount(),
                savedOrder.getCurrency()
        );

        return savedOrder;
    }

    @Transactional(readOnly = true)
    public Order getOrder(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    @Transactional
    public Order cancelOrder(UUID orderId) {
        Order order = getOrder(orderId);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            return order;
        }
        order.cancel();

        Order savedOrder = orderRepository.save(order);

        log.info(
                "event=ORDER_CANCELLED orderId={} status={}",
                savedOrder.getId(),
                savedOrder.getStatus()
        );

        return savedOrder;
    }

    /** Safe to repeat: an order already awaiting payment is returned as is. */
    @Transactional
    public Order beginPayment(UUID orderId) {
        Order order = getOrder(orderId);
        if (order.getStatus() == OrderStatus.PENDING_PAYMENT
                || order.getStatus() == OrderStatus.CONFIRMED) {
            return order;
        }
        order.markPendingPayment();
        return saveStatus(order);
    }

    /** Money has been taken, so a concurrent failure report must not win. */
    @Transactional
    public Order confirmPaid(UUID orderId) {
        Order order = getOrder(orderId);
        if (order.getStatus() == OrderStatus.CONFIRMED) {
            return order;
        }
        if (order.getStatus() == OrderStatus.PAYMENT_FAILED) {
            order.markPendingPayment();
        }
        order.confirm();
        return saveStatus(order);
    }

    @Transactional
    public Order markPaymentFailed(UUID orderId) {
        Order order = getOrder(orderId);
        if (order.getStatus() == OrderStatus.PAYMENT_FAILED) {
            return order;
        }
        order.markPaymentFailed();
        return saveStatus(order);
    }

    private Order saveStatus(Order order) {
        Order savedOrder = orderRepository.save(order);
        log.info(
                "event=ORDER_STATUS_CHANGED orderId={} status={}",
                savedOrder.getId(),
                savedOrder.getStatus()
        );
        return savedOrder;
    }

    public static class OrderNotFoundException
            extends RuntimeException {

        public OrderNotFoundException(UUID orderId) {
            super("Order not found: " + orderId);
        }
    }
}
