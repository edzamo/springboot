package com.ezamora.reactive.config;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

import com.ezamora.reactive.pricing.PricingService;
import java.math.BigDecimal;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

/** Estilo FUNCIONAL: rutas como valores (alternativa a las anotaciones). Útil para componer rutas dinámicamente. */
@Configuration
class PriceRoutes {

    @Bean
    RouterFunction<ServerResponse> priceRouter(PricingService pricing) {
        return route(GET("/fn/products/{id}/price"), req -> handle(req, pricing));
    }

    private Mono<ServerResponse> handle(ServerRequest req, PricingService pricing) {
        Long id = Long.valueOf(req.pathVariable("id"));
        return pricing.priceWithTax(id)
            .flatMap(price -> ServerResponse.ok().bodyValue(new PriceView(id, price)))
            .switchIfEmpty(ServerResponse.status(HttpStatus.NOT_FOUND).build());
    }

    record PriceView(Long id, BigDecimal priceWithTax) { }
}
