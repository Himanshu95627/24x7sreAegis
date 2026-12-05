
package aegis.sre.orders.core.port;


import aegis.sre.orders.core.domain.models.Order;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(UUID orderId);
}
