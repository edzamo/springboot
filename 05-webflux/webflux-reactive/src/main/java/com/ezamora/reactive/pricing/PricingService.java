package com.ezamora.reactive.pricing;

import com.ezamora.reactive.product.Product;
import com.ezamora.reactive.product.ProductRepository;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.function.Supplier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

/** Operadores de Reactor que más se usan en servicios reales. */
@Service
public class PricingService {

    private final ProductRepository repo;
    public PricingService(ProductRepository repo) { this.repo = repo; }

    /** map: transforma el valor (síncrono y rápido). */
    public Mono<BigDecimal> priceWithTax(Long id) {
        return repo.findById(id).map(p -> p.price().multiply(new BigDecimal("1.15")));
    }

    /** zip: espera a AMBOS en paralelo y los combina (dos llamadas independientes). */
    public Mono<String> label(Long id, Mono<String> promo) {
        return Mono.zip(repo.findById(id).map(Product::name), promo)
            .map(t -> t.getT1() + " — " + t.getT2());
    }

    /** flatMap: el siguiente paso devuelve otro Mono (otra llamada asíncrona). */
    public Mono<Product> raise(Long id, BigDecimal pct) {
        return repo.findById(id)
            .flatMap(p -> repo.save(new Product(p.id(), p.name(), p.price().multiply(BigDecimal.ONE.add(pct)))));
    }

    /** retryWhen con backoff + timeout + fallback: la receta de resiliencia con llamadas remotas inestables. */
    public <T> Mono<T> resilient(Supplier<Mono<T>> call, T fallback) {
        return Mono.defer(call)                                           // defer: re-ejecuta la llamada en cada reintento
            .timeout(Duration.ofSeconds(1))
            .retryWhen(Retry.backoff(3, Duration.ofMillis(10)))
            .onErrorReturn(fallback);                                     // si todo falla: valor alterno
    }
}
