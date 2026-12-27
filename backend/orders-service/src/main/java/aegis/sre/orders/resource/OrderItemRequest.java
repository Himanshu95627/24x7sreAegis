package aegis.sre.orders.resource;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

/** Name and price come from the catalog, never from the client. */
public record OrderItemRequest(

        @NotNull
        UUID productId,

        @Positive
        int quantity
) {
}
