//package aegis.sre.catalog.application.resource;
//
//public class ProductController {
//}

package aegis.sre.catalog.application.resource;

import aegis.sre.catalog.core.model.CreateProductCommand;
import aegis.sre.catalog.core.model.UpdateProductCommand;
import aegis.sre.catalog.core.servce.ProductApplicationService;
import aegis.sre.catalog.domain.model.Currency;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductApplicationService productService;

    public ProductController(
            ProductApplicationService productService
    ) {
        this.productService = productService;
    }

    // CREATE PRODUCT
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody ProductRequest request
    ) {

        CreateProductCommand command = new CreateProductCommand(
                request.name(),
                request.description(),
                request.price(),
                request.currency(),
                request.stock()
        );

        ProductResponse response = ProductResponse.from(
                productService.create(command)
        );

        URI location = URI.create(
                "/api/products/" + response.id()
        );

        return ResponseEntity
                .created(location)
                .body(response);
    }

    // GET ALL PRODUCTS
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts() {

        List<ProductResponse> products = productService
                .getAll()
                .stream()
                .map(ProductResponse::from)
                .toList();

        return ResponseEntity.ok(products);
    }

    // GET PRODUCT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(
            @PathVariable UUID id
    ) {

        ProductResponse response = ProductResponse.from(
                productService.getById(id)
        );

        return ResponseEntity.ok(response);
    }

    // UPDATE PRODUCT
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable UUID id,
            @Valid @RequestBody ProductRequest request
    ) {

        UpdateProductCommand command = new UpdateProductCommand(
                request.name(),
                request.description(),
                request.price(),
                request.currency(),
                request.stock()
        );

        ProductResponse response = ProductResponse.from(
                productService.update(id, command)
        );

        return ResponseEntity.ok(response);
    }

    // DELETE PRODUCT
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable UUID id
    ) {

        productService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
