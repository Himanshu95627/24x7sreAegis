package aegis.sre.catalog.adapter.db;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProductJpaRepository
        extends JpaRepository<ProductEntity, UUID> {
}