package com.ezamora.reactive;

import static org.assertj.core.api.Assertions.assertThat;

import com.ezamora.reactive.pricing.PricingService;
import com.ezamora.reactive.product.Product;
import com.ezamora.reactive.product.ProductRepository;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

/** StepVerifier: el "MockMvc" de lo reactivo. Se suscribe, verifica cada señal y exige que termine. */
@SpringBootTest
class ReactiveTests {

    @Autowired ProductRepository repo;
    @Autowired PricingService pricing;

    Long appleId;

    @BeforeEach
    void data() {
        repo.deleteAll().block();
        appleId = repo.save(new Product(null, "Manzana", new BigDecimal("1.00"))).block().id();
        repo.save(new Product(null, "Mango", new BigDecimal("3.00"))).block();
    }

    @Test
    void repository_streamsResults() {
        StepVerifier.create(repo.findByPriceGreaterThanEqual(new BigDecimal("2.00")).map(Product::name))
            .expectNext("Mango")
            .verifyComplete();
    }

    @Test
    void map_appliesTax() {
        StepVerifier.create(pricing.priceWithTax(appleId))
            .assertNext(p -> assertThat(p).isEqualByComparingTo("1.15"))
            .verifyComplete();
    }

    @Test
    void zip_combinesTwoSources() {
        StepVerifier.create(pricing.label(appleId, Mono.just("2x1 hoy")))
            .expectNext("Manzana — 2x1 hoy")
            .verifyComplete();
    }

    @Test
    void flatMap_chainsAnotherAsyncStep() {
        StepVerifier.create(pricing.raise(appleId, new BigDecimal("0.10")))
            .assertNext(p -> assertThat(p.price()).isEqualByComparingTo("1.10"))
            .verifyComplete();
    }

    @Test
    void emptyMono_whenMissing() {
        StepVerifier.create(pricing.priceWithTax(9999L)).verifyComplete();     // vacío, no error
    }

    @Test
    void resilient_retriesThenSucceeds() {
        AtomicInteger attempts = new AtomicInteger();
        var flaky = pricing.resilient(() -> Mono.fromSupplier(() -> {
            if (attempts.incrementAndGet() < 3) throw new IllegalStateException("falla transitoria");
            return "ok";
        }), "fallback");
        StepVerifier.create(flaky).expectNext("ok").verifyComplete();
        assertThat(attempts.get()).isEqualTo(3);
    }

    @Test
    void resilient_fallsBackWhenAlwaysFailing() {
        var broken = pricing.resilient(() -> Mono.<String>error(new IllegalStateException("caído")), "fallback");
        StepVerifier.create(broken).expectNext("fallback").verifyComplete();
    }

    @Test
    void resilient_timeoutFallsBack() {
        var slow = pricing.resilient(() -> Mono.just("tarde").delayElement(Duration.ofSeconds(3)), "fallback");
        StepVerifier.create(slow).expectNext("fallback").expectComplete().verify(Duration.ofSeconds(10));
    }
}
