package aegis.sre.catalog.adapter.db;


import aegis.sre.catalog.core.port.ProductRepository;
import aegis.sre.catalog.core.domain.model.Money;
import aegis.sre.catalog.core.domain.model.Product;
import aegis.sre.catalog.core.domain.model.ProductId;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ProductRepositoryAdapter implements ProductRepository {

    private final ProductJpaRepository repository;

    public ProductRepositoryAdapter(ProductJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Product save(Product product) {

        ProductEntity entity = new ProductEntity(
                product.getId().value(),
                product.getName(),
                product.getDescription(),
                product.getPrice().amount(),
                product.getPrice().currency(),
                product.getStock(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );

        ProductEntity saved = repository.save(entity);

        return Product.reconstitute(
                ProductId.of(saved.getId()),
                saved.getName(),
                saved.getDescription(),
                Money.of(
                        saved.getPrice(),
                        saved.getCurrency()
                ),
                saved.getStock(),
                saved.getCreatedAt(),
                saved.getUpdatedAt()
        );
    }

    @Override
    public Optional<Product> findById(ProductId productId) {

        return repository.findById(productId.value())
                .map(entity ->
                        Product.reconstitute(
                                ProductId.of(entity.getId()),
                                entity.getName(),
                                entity.getDescription(),
                                Money.of(
                                        entity.getPrice(),
                                        entity.getCurrency()
                                ),
                                entity.getStock(),
                                entity.getCreatedAt(),
                                entity.getUpdatedAt()
                        )
                );
    }

    @Override
    public List<Product> findAll() {

        return repository.findAll()
                .stream()
                .map(entity ->
                        Product.reconstitute(
                                ProductId.of(entity.getId()),
                                entity.getName(),
                                entity.getDescription(),
                                Money.of(
                                        entity.getPrice(),
                                        entity.getCurrency()
                                ),
                                entity.getStock(),
                                entity.getCreatedAt(),
                                entity.getUpdatedAt()
                        )
                )
                .toList();
    }

    @Override
    public void deleteById(ProductId productId) {
        repository.deleteById(productId.value());
    }

    @Override
    public boolean existsById(ProductId productId) {
        return repository.existsById(productId.value());
    }
}