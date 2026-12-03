package aegis.sre.catalog.core.model;


import aegis.sre.catalog.core.domain.model.Currency;

import java.math.BigDecimal;

public record CreateProductCommand(
        String name,
        String description,
        BigDecimal price,
        Currency currency,
        int stock
) {
}