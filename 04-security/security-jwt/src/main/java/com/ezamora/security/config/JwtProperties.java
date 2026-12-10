package com.ezamora.security.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Configuración tipada (en vez de @Value suelto): un record con constructor binding. */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(Duration ttl, String issuer) {}
