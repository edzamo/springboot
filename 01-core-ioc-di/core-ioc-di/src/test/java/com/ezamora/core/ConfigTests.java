package com.ezamora.core;

import static org.assertj.core.api.Assertions.assertThat;

import com.ezamora.core.config.AppConfig;
import com.ezamora.core.config.AuditTrail;
import com.ezamora.core.config.ShopProperties;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

/** ApplicationContextRunner: levanta un contexto mínimo para probar configuración sin arrancar la app entera. */
class ConfigTests {
    private final ApplicationContextRunner runner = new ApplicationContextRunner().withUserConfiguration(AppConfig.class);

    @Test
    void propertiesBindToTheRecord_withDefault() {
        runner.withPropertyValues("shop.name=Fruteria Ana").run(ctx -> {
            var props = ctx.getBean(ShopProperties.class);
            assertThat(props.name()).isEqualTo("Fruteria Ana");
            assertThat(props.maxItems()).isEqualTo(10);               // @DefaultValue
        });
    }

    @Test
    void conditionalBeanExistsOnlyWhenPropertyIsTrue() {
        runner.run(ctx -> assertThat(ctx).doesNotHaveBean(AuditTrail.class));
        runner.withPropertyValues("app.feature.audit=true").run(ctx -> assertThat(ctx).hasSingleBean(AuditTrail.class));
    }

    @Test
    void invalidPropertiesStopTheContext() {
        runner.withPropertyValues("shop.max-items=0").run(ctx -> assertThat(ctx).hasFailed());   // fail-fast al arrancar
    }
}
