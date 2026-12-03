package aegis.sre.catalog.core.port;



import aegis.sre.catalog.core.domain.model.Product;
import aegis.sre.catalog.core.domain.model.ProductId;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    Product save(Product product);

    Optional<Product> findById(ProductId productId);

    List<Product> findAll();

    void deleteById(ProductId productId);

    boolean existsById(ProductId productId);
}