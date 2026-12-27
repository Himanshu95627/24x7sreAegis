package aegis.sre.catalog.core.servce;


import aegis.sre.catalog.core.model.CreateProductCommand;
import aegis.sre.catalog.core.model.ProductResult;
import aegis.sre.catalog.core.model.UpdateProductCommand;
import aegis.sre.catalog.core.port.ProductRepository;
import aegis.sre.catalog.core.domain.exception.ProductNotFoundException;
import aegis.sre.catalog.core.domain.model.Money;
import aegis.sre.catalog.core.domain.model.Product;
import aegis.sre.catalog.core.domain.model.ProductId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProductApplicationService {

    private static final Logger log =
            LoggerFactory.getLogger(ProductApplicationService.class);

    private final ProductRepository productRepository;

    public ProductApplicationService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductResult create(CreateProductCommand command) {

        Product product = Product.create(
                command.name(),
                command.description(),
                command.imageUrl(),
                Money.of(
                        command.price(),
                        command.currency()
                ),
                command.stock()
        );

        Product savedProduct = productRepository.save(product);

        log.info(
                "event=PRODUCT_CREATED productId={} name={} stock={}",
                savedProduct.getId().value(),
                savedProduct.getName(),
                savedProduct.getStock()
        );

        return ProductResult.from(savedProduct);
    }

    @Transactional(readOnly = true)
    public ProductResult getById(UUID id) {

        ProductId productId = ProductId.of(id);

        Product product = productRepository
                .findById(productId)
                .orElseThrow(() -> {
                    log.warn(
                            "event=PRODUCT_NOT_FOUND productId={}",
                            id
                    );

                    return new ProductNotFoundException(productId);
                });

        log.debug(
                "event=PRODUCT_FETCHED productId={}",
                id
        );

        return ProductResult.from(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResult> getAll() {

        log.debug("event=PRODUCT_LIST_FETCHED");

        return productRepository
                .findAll()
                .stream()
                .map(ProductResult::from)
                .toList();
    }

    public ProductResult update(
            UUID id,
            UpdateProductCommand command
    ) {

        ProductId productId = ProductId.of(id);

        Product product = productRepository
                .findById(productId)
                .orElseThrow(() -> {
                    log.warn(
                            "event=PRODUCT_NOT_FOUND productId={}",
                            id
                    );

                    return new ProductNotFoundException(productId);
                });

        product.update(
                command.name(),
                command.description(),
                command.imageUrl(),
                Money.of(
                        command.price(),
                        command.currency()
                ),
                command.stock()
        );

        Product savedProduct = productRepository.save(product);

        log.info(
                "event=PRODUCT_UPDATED productId={} stock={}",
                savedProduct.getId().value(),
                savedProduct.getStock()
        );

        return ProductResult.from(savedProduct);
    }

    public void delete(UUID id) {

        ProductId productId = ProductId.of(id);

        if (!productRepository.existsById(productId)) {

            log.warn(
                    "event=PRODUCT_NOT_FOUND productId={}",
                    id
            );

            throw new ProductNotFoundException(productId);
        }

        productRepository.deleteById(productId);

        log.info(
                "event=PRODUCT_DELETED productId={}",
                id
        );
    }
}