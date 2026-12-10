package com.ezamora.web.fruit;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** DTO inmutable (record) con las reglas de validación junto a los campos. La entidad de BD sería otra clase. */
@Schema(description = "Una fruta del catálogo")
public record Fruit(
    Long id,
    @NotBlank @Size(max = 40) @Schema(example = "Manzana") String name,
    @Positive @Schema(example = "0.50") BigDecimal price) {

    public Fruit withId(Long newId) { return new Fruit(newId, name, price); }
}
