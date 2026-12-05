
package aegis.sre.orders.resource;


import aegis.sre.orders.core.OrderApplicationService;
import aegis.sre.orders.core.domain.models.Order;
import aegis.sre.orders.core.domain.models.OrderItem;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderApplicationService orderService;

    public OrderController(OrderApplicationService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(
            @Valid @RequestBody CreateOrderRequest request
    ) {
        List<OrderItem> items = request.items()
                .stream()
                .map(this::toDomain)
                .toList();

        Order order = orderService.createOrder(
                request.customerId(),
                request.currency(),
                items
        );

        return OrderResponse.from(order);
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrder(
            @PathVariable UUID orderId
    ) {
        return OrderResponse.from(
                orderService.getOrder(orderId)
        );
    }

    @GetMapping("/{orderId}/items")
    public List<OrderItemResponse> getOrderItems(
            @PathVariable UUID orderId
    ) {
        return orderService.getOrder(orderId)
                .getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getProductId(),
                        item.getProductName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubtotal()
                ))
                .toList();
    }

    @PostMapping("/{orderId}/cancel")
    public OrderResponse cancelOrder(
            @PathVariable UUID orderId
    ) {
        return OrderResponse.from(
                orderService.cancelOrder(orderId)
        );
    }

    private OrderItem toDomain(OrderItemRequest request) {
        return OrderItem.create(
                request.productId(),
                request.productName(),
                request.quantity(),
                request.unitPrice()
        );
    }
}
