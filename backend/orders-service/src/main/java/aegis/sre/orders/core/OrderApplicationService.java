package aegis.sre.orders.core;


import aegis.sre.orders.core.domain.models.Order;
import aegis.sre.orders.core.domain.models.OrderItem;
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

        order.cancel();

        Order savedOrder = orderRepository.save(order);

        log.info(
                "event=ORDER_CANCELLED orderId={} status={}",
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
