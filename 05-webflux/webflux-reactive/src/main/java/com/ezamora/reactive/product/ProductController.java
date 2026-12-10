package com.ezamora.reactive.product;

import java.time.Duration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Estilo ANOTADO: igual que MVC, pero devuelve Mono (0..1) y Flux (0..N). Nada se ejecuta hasta que alguien se suscribe. */
@RestController
@RequestMapping("/products")
class ProductController {

    private final ProductRepository repo;
    ProductController(ProductRepository repo) { this.repo = repo; }

    @GetMapping
    Flux<Product> all() { return repo.findAll(); }

    @GetMapping("/{id}")
    Mono<Product> one(@PathVariable Long id) {
        return repo.findById(id)
            .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el producto " + id)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Mono<Product> create(@RequestBody Product p) { return repo.save(new Product(null, p.name(), p.price())); }

    /** Server-Sent Events: el cliente recibe elementos a medida que se emiten (un "goteo"), no todo al final. */
    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    Flux<Product> stream() {
        return repo.findAll().delayElements(Duration.ofMillis(100));
    }
}
