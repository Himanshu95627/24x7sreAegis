
package aegis.sre.orders.adapter.db;


import aegis.sre.orders.core.domain.models.Order;
import aegis.sre.orders.core.domain.models.OrderItem;
import aegis.sre.orders.core.port.OrderRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class OrderRepositoryAdapter implements OrderRepository {

    private final OrderJpaRepository repository;

    public OrderRepositoryAdapter(OrderJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Order save(Order order) {
        OrderEntity entity = new OrderEntity(
                order.getId(),
                order.getCustomerId(),
                order.getCurrency(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getVersion()
        );

        order.getItems().forEach(item ->
                entity.addItem(
                        new OrderItemEntity(
                                item.getId(),
                                item.getProductId(),
                                item.getProductName(),
                                item.getQuantity(),
                                item.getUnitPrice()
                        )
                )
        );

        OrderEntity saved = repository.saveAndFlush(entity);

        return toDomain(saved);
    }

    @Override
    public Optional<Order> findById(UUID orderId) {
        return repository.findById(orderId)
                .map(this::toDomain);
    }

    private Order toDomain(OrderEntity entity) {
        List<OrderItem> items = entity.getItems()
                .stream()
                .map(item -> OrderItem.reconstitute(
                        item.getId(),
                        item.getProductId(),
                        item.getProductName(),
                        item.getQuantity(),
                        item.getUnitPrice()
                ))
                .toList();

        return Order.reconstitute(
                entity.getId(),
                entity.getCustomerId(),
                entity.getCurrency(),
                items,
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getVersion()
        );
    }
}
