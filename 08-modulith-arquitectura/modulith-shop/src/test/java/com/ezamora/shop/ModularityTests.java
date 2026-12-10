package com.ezamora.shop;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

class ModularityTests {

    static final ApplicationModules modules = ApplicationModules.of(ShopApplication.class);

    @Test
    void detectsTheThreeModules() {
        assertThat(modules.stream().map(m -> m.getIdentifier().toString()))
            .containsExactlyInAnyOrder("orders", "inventory", "notifications");
    }

    /** Falla si alguien rompe los límites: acceso a internos de otro módulo o dependencias circulares. */
    @Test
    void architectureIsRespected() {
        modules.verify();
    }

    /** Genera los diagramas (PlantUML) desde el código real: la documentación no se desactualiza. */
    @Test
    void generatesDiagrams() throws Exception {
        new Documenter(modules).writeModulesAsPlantUml();
        assertThat(Files.list(Path.of("build/spring-modulith-docs")).count()).isGreaterThan(0);
    }
}
