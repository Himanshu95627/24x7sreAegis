
package aegis.sre.orders.resource;


import aegis.sre.orders.core.CheckoutService;
import aegis.sre.orders.core.CheckoutService.OrderLine;
import aegis.sre.orders.core.OrderApplicationService;
import aegis.sre.orders.core.domain.models.Order;
import aegis.sre.orders.core.domain.models.PaymentOutcome;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderApplicationService orderService;
    private final CheckoutService checkoutService;

    public OrderController(
            OrderApplicationService orderService,
            CheckoutService checkoutService
    ) {
        this.orderService = orderService;
        this.checkoutService = checkoutService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(
            @Valid @RequestBody CreateOrderRequest request
    ) {
        List<OrderLine> lines = request.items()
                .stream()
                .map(item -> new OrderLine(
                        item.productId(),
                        item.quantity()
                ))
                .toList();

        Order order = checkoutService.placeOrder(
                request.customerId(),
                request.currency(),
                lines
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
                checkoutService.cancel(orderId)
        );
    }

    @PostMapping("/{orderId}/payments")
    public CheckoutResponse payOrder(
            @PathVariable UUID orderId,
            @RequestBody(required = false) PayOrderRequest request
    ) {
        PaymentOutcome outcome =
                request == null || request.outcome() == null
                        ? PaymentOutcome.SUCCESS
                        : request.outcome();

        return CheckoutResponse.from(
                checkoutService.pay(orderId, outcome)
        );
    }
}
