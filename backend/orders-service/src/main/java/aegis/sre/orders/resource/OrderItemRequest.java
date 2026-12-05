package aegis.sre.orders.resource;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemRequest(

        @NotNull
        UUID productId,

        @NotBlank
        String productName,

        @Positive
        int quantity,

        @NotNull
        @DecimalMin("0.00")
        BigDecimal unitPrice

) {
}
