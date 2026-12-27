package aegis.sre.catalog.application.resource;

import aegis.sre.catalog.core.servce.StockService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Internal API for the order service; the BFF does not expose it. */
@RestController
@RequestMapping("/api/v1/stock-reservations/{orderId}")
public class StockReservationController {

    private final StockService stockService;

    public StockReservationController(StockService stockService) {
        this.stockService = stockService;
    }

    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reserve(
            @PathVariable UUID orderId,
            @Valid @RequestBody StockReservationRequest request
    ) {
        stockService.reserve(orderId, request.quantities());
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void release(@PathVariable UUID orderId) {
        stockService.release(orderId);
    }
}
