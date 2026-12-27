package aegis.sre.catalog.application.resource;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Map;
import java.util.UUID;

/** Quantity to hold for each product ID. */
public record StockReservationRequest(

        @NotEmpty
        Map<@NotNull UUID, @NotNull @Positive Integer> quantities
) {
}
