package com.ezamora.web.fruit;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.net.URI;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * Controlador DELGADO: traduce HTTP <-> aplicación. Sin lógica de negocio.
 * Versionado por ruta (/api/v1). Códigos: 200, 201 + Location, 204, 400, 404, 413.
 */
@RestController
@RequestMapping("/api/v1/fruits")
@Tag(name = "Frutas")
class FruitController {

    private final FruitRepository repo;

    FruitController(FruitRepository repo) { this.repo = repo; }

    /** Parámetros de consulta opcionales: ?minPrice=0.5&page=0&size=10 */
    @GetMapping
    @Operation(summary = "Lista frutas, con filtro por precio mínimo y paginación")
    List<Fruit> list(@RequestParam(required = false) BigDecimal minPrice,
                     @RequestParam(defaultValue = "0") int page,
                     @RequestParam(defaultValue = "10") int size) {
        return repo.findAll().stream()
            .filter(f -> minPrice == null || f.price().compareTo(minPrice) >= 0)
            .sorted(Comparator.comparing(Fruit::id))
            .skip((long) page * size).limit(size)
            .toList();
    }

    @GetMapping("/{id}")
    Fruit get(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> new FruitNotFoundException(id));    // → 404 en el advice
    }

    /** @Valid dispara la validación del cuerpo; si falla → 400 con la lista de campos. */
    @PostMapping
    ResponseEntity<Fruit> create(@Valid @RequestBody Fruit fruit) {
        Fruit saved = repo.save(new Fruit(null, fruit.name(), fruit.price()));
        return ResponseEntity.created(URI.create("/api/v1/fruits/" + saved.id())).body(saved);   // 201 + Location
    }

    @PutMapping("/{id}")
    Fruit update(@PathVariable Long id, @Valid @RequestBody Fruit fruit) {
        repo.findById(id).orElseThrow(() -> new FruitNotFoundException(id));
        return repo.save(new Fruit(id, fruit.name(), fruit.price()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        if (!repo.deleteById(id)) throw new FruitNotFoundException(id);
    }

    /** Subida de archivos (multipart). El límite está en application.yml (1 MB). */
    @PostMapping(path = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Map<String, Object> upload(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        repo.findById(id).orElseThrow(() -> new FruitNotFoundException(id));
        return Map.of("fruitId", id, "filename", String.valueOf(file.getOriginalFilename()), "bytes", file.getSize());
    }
}
