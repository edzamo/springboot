package com.ezamora.web.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** CORS global: qué orígenes (otros dominios, p. ej. un frontend Angular) pueden llamar a la API desde el navegador. */
@Configuration
class WebConfig implements WebMvcConfigurer {

    private final String[] origins;

    WebConfig(@Value("${app.cors.allowed-origins}") String[] origins) { this.origins = origins; }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOrigins(origins)
            .allowedMethods("GET", "POST", "PUT", "DELETE")
            .maxAge(3600);
    }
}
