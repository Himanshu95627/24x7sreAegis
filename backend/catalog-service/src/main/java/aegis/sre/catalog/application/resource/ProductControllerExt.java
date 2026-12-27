package aegis.sre.catalog.application.resource;

import aegis.sre.catalog.core.model.CreateProductCommand;
import aegis.sre.catalog.core.model.UpdateProductCommand;
import aegis.sre.catalog.core.model.ProductResult;

public final class ProductControllerExt {

    private ProductControllerExt() {
    }

    public static CreateProductCommand toCreateCommand(ProductRequest request) {
        return new CreateProductCommand(
                request.name(),
                request.description(),
                request.imageUrl(),
                request.price(),
                request.currency(),
                request.stock()
        );
    }

    public static UpdateProductCommand toUpdateCommand(ProductRequest request) {
        return new UpdateProductCommand(
                request.name(),
                request.description(),
                request.imageUrl(),
                request.price(),
                request.currency(),
                request.stock()
        );
    }

    public static ProductResponse toResponse(ProductResult result) {
        return new ProductResponse(
                result.id(),
                result.name(),
                result.description(),
                result.imageUrl(),
                result.price(),
                result.currency(),
                result.stock(),
                result.createdAt(),
                result.updatedAt()
        );
    }
}