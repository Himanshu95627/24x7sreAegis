package aegis.sre.catalog.core.domain.model;

import java.util.Objects;
import java.util.UUID;

public record ProductId(UUID value) {
    public ProductId {
        Objects.requireNonNull(value,"Product id cannot be null");
    }
    public static ProductId generate(){
        return new ProductId(UUID.randomUUID());
    }

    public static ProductId of(UUID value){
        return new ProductId(value);
    }
}
