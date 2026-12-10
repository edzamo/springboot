# security-jwt — API REST protegida con JWT

**Qué es:** una API pequeña que muestra Spring Security 7 tal como se usa hoy: un usuario se identifica con HTTP Basic, recibe un **JWT** y con él llama al resto de la API. Cubre rutas protegidas, roles, seguridad por método, CORS y errores 401/403 claros.

| | |
|---|---|
| **Versiones** | Spring Boot 4.2.0 · Spring Security 7 · Java 21 · Gradle (wrapper) |
| **Corre con** | `./gradlew bootRun` · pruebas: `./gradlew test` (7 pruebas ✅) |
| **Tema en el índice** | [`../README.md`](../README.md) |

## 🍎 Con la frutería
El **mostrador** (`/auth/token`) comprueba tu carnet y te entrega una **pulsera con fecha de caducidad** (el JWT) que dice quién eres y qué rol tienes. Después, en cada sección de la tienda, el guardia solo mira la **pulsera** (`/api/**`), no vuelve a pedirte el carnet. Algunas secciones exigen pulsera de administrador, y algunos cajones solo los abre su dueño.

## Arquitectura
```mermaid
graph LR
    C["Cliente"] -->|"POST /auth/token<br/>HTTP Basic"| F1["Cadena 1<br/>/auth/**"]
    F1 --> T["TokenController<br/>firma el JWT (RS256)"]
    C -->|"GET /api/...<br/>Authorization: Bearer"| F2["Cadena 2<br/>Resource Server"]
    F2 -->|"valida firma, expiración"| D["JwtDecoder"]
    F2 --> A["ApiController"]
    A --> R["ReportService<br/>@PreAuthorize"]
```

### Flujo completo
```mermaid
sequenceDiagram
    participant U as Cliente
    participant T as /auth/token
    participant A as /api/*
    U->>T: POST (usuario y contraseña, Basic)
    T-->>U: 200 { access_token, expires_in }
    U->>A: GET /api/me (Bearer token)
    A->>A: JwtDecoder valida firma y expiración
    A->>A: JwtAuthenticationConverter: claim roles → ROLE_*
    A-->>U: 200 { user, roles }
    U->>A: GET /api/admin/stats (rol USER)
    A-->>U: 403 problem+json
```

## Endpoints
| Método y ruta | Quién entra | Qué demuestra |
|---|---|---|
| `GET /api/public/ping` | Todos | Ruta pública (`permitAll`) |
| `POST /auth/token` | Usuario con Basic | Emitir un JWT |
| `GET /api/me` | Cualquier token válido | `@AuthenticationPrincipal Jwt` |
| `GET /api/admin/stats` | Solo `ROLE_ADMIN` | Regla por ruta (`hasRole`) |
| `GET /api/reports/{owner}` | El dueño o ADMIN | **Seguridad por método** (`@PreAuthorize` con SpEL) |

Usuarios de demo: `ana / user123` (USER) y `root / admin123` (USER, ADMIN). *Solo en memoria, para la demo.*

```sh
TOKEN=$(curl -s -u ana:user123 -X POST localhost:8080/auth/token | python3 -c "import sys,json;print(json.load(sys.stdin)['access_token'])")
curl -H "Authorization: Bearer $TOKEN" localhost:8080/api/me
```

## Qué hay en cada archivo
| Archivo | Para qué |
|---|---|
| [`config/SecurityConfig.java`](src/main/java/com/ezamora/security/config/SecurityConfig.java) | **El corazón:** dos `SecurityFilterChain`, `@EnableMethodSecurity`, claves RSA, `JwtEncoder`/`JwtDecoder`, conversor de roles, errores 401/403, CORS, `PasswordEncoder` |
| [`config/JwtProperties.java`](src/main/java/com/ezamora/security/config/JwtProperties.java) | `@ConfigurationProperties` con `record` |
| [`web/TokenController.java`](src/main/java/com/ezamora/security/web/TokenController.java) | Construye y firma el JWT |
| [`web/ApiController.java`](src/main/java/com/ezamora/security/web/ApiController.java) | Endpoints protegidos |
| [`web/ReportService.java`](src/main/java/com/ezamora/security/web/ReportService.java) | Regla de acceso junto a la lógica |
| [`SecurityJwtApplicationTests.java`](src/test/java/com/ezamora/security/SecurityJwtApplicationTests.java) | Flujo completo, 401, 403, roles y seguridad por método |

## Conceptos que practica (para el repaso)
`SecurityFilterChain` · `@Order` y `securityMatcher` (varias cadenas) · DSL con lambdas · `authorizeHttpRequests` · `oauth2ResourceServer(jwt)` · `JwtAuthenticationConverter` · `@EnableMethodSecurity` + `@PreAuthorize` · `@AuthenticationPrincipal` · `PasswordEncoder` · CORS · CSRF desactivado en API sin estado · `jwt()` y `httpBasic()` para pruebas.

## Limitaciones a propósito
- Las claves RSA se **generan al arrancar**: los tokens mueren al reiniciar. En real, un **servidor de autorización** (Keycloak, Entra ID, Auth0 o Spring Authorization Server) emite el token y la API solo valida con su JWKS.
- Usuarios en memoria: en real, base de datos con Spring Data.
- Sin *refresh token* ni revocación.

## Antes → ahora
Qué cambió frente a Boot 2 (`WebSecurityConfigurerAdapter`, `antMatchers`, `.and()`): [`../../00-historia-y-evolucion.md`](../../00-historia-y-evolucion.md#3-spring-security).
