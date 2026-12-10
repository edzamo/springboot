package com.ezamora.security.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Seguridad de la API. Dos cadenas de filtros, cada una con su propio ámbito:
 *  1) /auth/**  -> HTTP Basic: el usuario se identifica y recibe un JWT.
 *  2) el resto  -> Resource Server: exige un JWT válido en "Authorization: Bearer ...".
 *
 * Antes (Boot 2): clase que heredaba de WebSecurityConfigurerAdapter.
 * Ahora: beans SecurityFilterChain y DSL con lambdas.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity   // habilita @PreAuthorize / @PostAuthorize (antes: @EnableGlobalMethodSecurity)
public class SecurityConfig {

    // ---------- Cadena 1: emisión de token ----------
    @Bean
    @Order(1)
    SecurityFilterChain tokenChain(HttpSecurity http) throws Exception {
        return http
            .securityMatcher("/auth/**")
            .authorizeHttpRequests(a -> a.anyRequest().authenticated())
            .httpBasic(Customizer.withDefaults())
            .csrf(AbstractHttpConfigurer::disable)           // sin sesión ni cookies: no aplica CSRF
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .build();
    }

    // ---------- Cadena 2: API protegida con JWT ----------
    @Bean
    @Order(2)
    SecurityFilterChain apiChain(HttpSecurity http,
                                 AuthenticationEntryPoint entryPoint,
                                 AccessDeniedHandler deniedHandler,
                                 JwtAuthenticationConverter jwtConverter) throws Exception {
        return http
            .cors(Customizer.withDefaults())                  // usa el bean CorsConfigurationSource
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.GET, "/api/public/**", "/actuator/health/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")   // regla por ruta
                .anyRequest().authenticated())
            .oauth2ResourceServer(o -> o
                .jwt(j -> j.jwtAuthenticationConverter(jwtConverter))
                .authenticationEntryPoint(entryPoint))        // 401 con cuerpo claro
            .exceptionHandling(e -> e
                .authenticationEntryPoint(entryPoint)
                .accessDeniedHandler(deniedHandler))          // 403 con cuerpo claro
            .build();
    }

    // ---------- Usuarios y contraseñas ----------
    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();   // BCrypt por defecto
    }

    /** Usuarios en memoria SOLO para la demo. En real: base de datos o un proveedor externo (Keycloak, Entra ID). */
    @Bean
    UserDetailsService users(PasswordEncoder encoder,
                             @Value("${app.demo.user-password:user123}") String userPwd,
                             @Value("${app.demo.admin-password:admin123}") String adminPwd) {
        return new InMemoryUserDetailsManager(
            User.withUsername("ana").password(encoder.encode(userPwd)).roles("USER").build(),
            User.withUsername("root").password(encoder.encode(adminPwd)).roles("USER", "ADMIN").build());
    }

    // ---------- JWT: claves, emisión y validación ----------
    /** Par RSA generado al arrancar. Los tokens dejan de valer al reiniciar: es una demo.
     *  En producción el emisor es un servidor de autorización y la API solo valida con su JWKS. */
    @Bean
    RSAKey rsaKey() throws Exception {
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
        gen.initialize(2048);
        KeyPair pair = gen.generateKeyPair();
        return new RSAKey.Builder((RSAPublicKey) pair.getPublic())
            .privateKey((RSAPrivateKey) pair.getPrivate())
            .keyID("demo-key-1")
            .build();
    }

    @Bean
    JwtEncoder jwtEncoder(RSAKey rsaKey) {
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(rsaKey)));
    }

    @Bean
    JwtDecoder jwtDecoder(RSAKey rsaKey) throws Exception {
        return NimbusJwtDecoder.withPublicKey(rsaKey.toRSAPublicKey()).build();
    }

    /** Traduce el claim "roles" del token a authorities "ROLE_*". */
    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("roles");
        authorities.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }

    // ---------- Errores 401 / 403 (RFC 9457: application/problem+json) ----------
    @Bean
    AuthenticationEntryPoint problemEntryPoint() {
        return (request, response, ex) -> writeProblem(response, 401, "No autenticado",
            "Falta un token válido o ha expirado.");
    }

    @Bean
    AccessDeniedHandler problemDeniedHandler() {
        return (request, response, ex) -> writeProblem(response, 403, "Acceso denegado",
            "No tienes permiso para este recurso.");
    }

    private static void writeProblem(jakarta.servlet.http.HttpServletResponse response,
                                     int status, String title, String detail) throws java.io.IOException {
        response.setStatus(status);
        response.setContentType("application/problem+json");
        response.getWriter().write(
            "{\"type\":\"about:blank\",\"title\":\"%s\",\"status\":%d,\"detail\":\"%s\"}"
                .formatted(title, status, detail));
    }

    // ---------- CORS ----------
    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.allowed-origins}") List<String> origins) {
        CorsConfiguration cfg = new CorsConfiguration();
        cfg.setAllowedOrigins(origins);
        cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        cfg.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", cfg);
        return source;
    }
}
