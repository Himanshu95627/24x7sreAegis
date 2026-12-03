package aegis.sre.catalog.core.domain.exception;


import aegis.sre.catalog.core.domain.model.ProductId;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(ProductId productId) {
        super("Product not found: " + productId.value());
    }
}