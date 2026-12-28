package aegis.sre.orders.resource;

import aegis.sre.orders.core.CheckoutService.CheckoutResult;

import java.util.UUID;

public record CheckoutResponse(
        OrderResponse order,
        UUID paymentId,
        String paymentStatus
) {

    public static CheckoutResponse from(CheckoutResult result) {
        return new CheckoutResponse(
                OrderResponse.from(result.order()),
                result.payment().id(),
                result.payment().status()
        );
    }
}
