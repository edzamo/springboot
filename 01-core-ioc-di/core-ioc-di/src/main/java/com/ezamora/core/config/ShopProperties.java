package com.ezamora.core.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Configuración tipada: un record agrupa lo que antes eran varios @Value sueltos y valida al arrancar (fail-fast). */
@ConfigurationProperties(prefix = "shop")
public record ShopProperties(String name, @DefaultValue("10") int maxItems) {
    public ShopProperties {
        if (maxItems <= 0) {
            throw new IllegalArgumentException("shop.max-items debe ser mayor que 0");
        }
    }
}
