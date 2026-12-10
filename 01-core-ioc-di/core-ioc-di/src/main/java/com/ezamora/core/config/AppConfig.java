package com.ezamora.core.config;

import java.time.Clock;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Java config: @Bean para clases que NO son tuyas (no puedes ponerles @Component). Reemplaza al XML. */
@Configuration
@EnableConfigurationProperties(ShopProperties.class)
public class AppConfig {

    @Bean
    Clock clock() { return Clock.systemUTC(); }

    /** Solo existe si app.feature.audit=true: así funciona la auto-configuración de Boot por dentro. */
    @Bean
    @ConditionalOnProperty(name = "app.feature.audit", havingValue = "true")
    AuditTrail auditTrail() { return new AuditTrail(); }
}
