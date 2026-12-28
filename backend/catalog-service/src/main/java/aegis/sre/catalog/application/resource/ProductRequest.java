package aegis.sre.catalog.application.resource;

import aegis.sre.catalog.core.domain.model.Currency;
import aegis.sre.catalog.core.model.CreateProductCommand;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 255, message = "Name cannot exceed 255 characters")
        String name,

        @Size(max = 5000, message = "Description cannot exceed 5000 characters")
        String description,

        @Size(max = 500, message = "Image URL cannot exceed 500 characters")
        String imageUrl,

        @NotNull(message = "Price is required")
        @DecimalMin(
                value = "0.00",
                inclusive = true,
                message = "Price cannot be negative"
        )
        @Digits(
                integer = 17,
                fraction = 2,
                message = "Price must have at most 2 decimal places"
        )
        BigDecimal price,

        @NotNull(message = "Currency is required")
        Currency currency,

        @Min(value = 0, message = "Stock cannot be negative")
        int stock
) {
        public CreateProductCommand toCreateProductCommand(ProductRequest request){
                return new CreateProductCommand(
                        request.name(), request.description(), request.imageUrl(), request.price(),request.currency(), request.stock()
                );
        }
}