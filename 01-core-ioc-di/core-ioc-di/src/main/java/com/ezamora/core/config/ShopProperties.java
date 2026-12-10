package com.ezamora.core.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Configuración tipada: un record agrupa lo que antes eran varios @Value sueltos. */
@ConfigurationProperties(prefix = "shop")
public record ShopProperties(String name, @DefaultValue("10") int maxItems) { }
