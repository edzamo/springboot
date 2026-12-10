package com.ezamora.reactive.product;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

/** R2DBC: acceso a BD NO bloqueante. Devuelve Mono/Flux en vez de Optional/List. */
public interface ProductRepository extends ReactiveCrudRepository<Product, Long> {
    Flux<Product> findByPriceGreaterThanEqual(java.math.BigDecimal min);
}
