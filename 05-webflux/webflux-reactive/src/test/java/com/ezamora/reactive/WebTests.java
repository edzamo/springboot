package com.ezamora.reactive;

import static org.assertj.core.api.Assertions.assertThat;

import com.ezamora.reactive.product.Product;
import com.ezamora.reactive.product.ProductRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

/** WebTestClient: prueba los endpoints (anotados y funcionales) sin abrir un puerto real. */
@SpringBootTest
@AutoConfigureWebTestClient
class WebTests {

    @Autowired WebTestClient web;
    @Autowired ProductRepository repo;
    Long id;

    @BeforeEach
    void data() {
        repo.deleteAll().block();
        id = repo.save(new Product(null, "Manzana", new BigDecimal("1.00"))).block().id();
    }

    @Test
    void annotated_get_and_404() {
        web.get().uri("/products/{id}", id).exchange().expectStatus().isOk().expectBody().jsonPath("$.name").isEqualTo("Manzana");
        web.get().uri("/products/9999").exchange().expectStatus().isNotFound();
    }

    @Test
    void annotated_create_is201() {
        web.post().uri("/products").contentType(MediaType.APPLICATION_JSON).bodyValue("{\"name\":\"Pera\",\"price\":2.50}")
            .exchange().expectStatus().isCreated().expectBody().jsonPath("$.id").isNotEmpty();
    }

    @Test
    void functional_route_returnsPriceWithTax() {
        web.get().uri("/fn/products/{id}/price", id).exchange().expectStatus().isOk()
            .expectBody().jsonPath("$.priceWithTax").isEqualTo(1.15);
        web.get().uri("/fn/products/9999/price").exchange().expectStatus().isNotFound();
    }

    @Test
    void sse_streamsElements() {
        var items = web.get().uri("/products/stream").accept(MediaType.TEXT_EVENT_STREAM).exchange()
            .expectStatus().isOk().returnResult(Product.class).getResponseBody().collectList().block();
        assertThat(items).hasSize(1);
    }
}
