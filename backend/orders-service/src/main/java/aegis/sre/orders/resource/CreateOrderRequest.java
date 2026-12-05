package aegis.sre.orders.resource;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record CreateOrderRequest(

        @NotBlank
        String customerId,

        @NotBlank
        @Pattern(regexp = "[A-Z]{3}", message = "Currency must be a 3-letter ISO code")
        String currency,

        @NotEmpty
        List<@Valid OrderItemRequest> items

) {
}
