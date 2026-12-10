# 04 · Spring Security

**Foco de repaso (prioridad A).** Autenticación, autorización, JWT y seguridad por método con Spring Security 7 (Boot 4).

## Proyectos
| Proyecto | Qué hace | Estado |
|---|---|---|
| [`security-jwt/`](security-jwt/) | API con HTTP Basic → JWT → rutas por rol → seguridad por método → CORS → errores 401/403. 7 pruebas | ✅ |

## Lo que se pregunta siempre (anotaciones y piezas)
| Pieza | Para qué |
|---|---|
| `@EnableWebSecurity` + bean `SecurityFilterChain` | Define la cadena de filtros (reemplaza a `WebSecurityConfigurerAdapter`) |
| `authorizeHttpRequests` + `requestMatchers` | Reglas por ruta |
| `@EnableMethodSecurity` | Activa la seguridad por método |
| `@PreAuthorize` / `@PostAuthorize` / `@Secured` | Reglas por método con SpEL |
| `@AuthenticationPrincipal` | Usuario actual en el controlador |
| `PasswordEncoder` (BCrypt, `DelegatingPasswordEncoder`) | Contraseñas siempre con hash |
| `UserDetailsService` · `AuthenticationManager` · `AuthenticationProvider` | Cómo se autentica |
| `OncePerRequestFilter` | Filtro propio y su posición en la cadena |
| `oauth2ResourceServer(jwt)` | Validar JWT sin escribir el filtro |
| `@WithMockUser`, `jwt()`, `httpBasic()` | Pruebas de seguridad |

## Cubierto y pendiente
| Tema | Estado |
|---|---|
| Basic, JWT (emisión y validación), roles, método, CORS, CSRF en API sin estado | ✅ en `security-jwt` |
| Usuarios en base de datos (Spring Data + `UserDetailsService`) | ⏳ cuando exista `03-data` |
| OAuth2 login / cliente (Google, GitHub) | ⏳ |
| Spring Authorization Server (emitir tokens de verdad) | ⏳ |
| Filtro JWT propio con `OncePerRequestFilter` | ⏳ (comparativa con el resource server) |

> Referencia: [`resumenSeguridadSpring.pdf`](resumenSeguridadSpring.pdf) (resumen de curso, conservado).
>
> El material antiguo (Boot 2.x: `WebSecurityConfigurerAdapter`, JWT escrito a mano, OAuth2 con servidor propio, 28 carpetas paso a paso) se retiró. Sigue disponible en el tag de git `pre-reestructura` (carpeta `spring-security/`) y la evolución está en [`../00-historia-y-evolucion.md`](../00-historia-y-evolucion.md#3-spring-security).
