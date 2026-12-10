# Spring Learning Lab

Repositorio de **estudio y práctica de Spring** (Boot 4.2 · Java 21): un proyecto por tema, cada uno con pruebas que enseñan, README propio y diagramas. Reestructurado en dic-2026 a partir de ~217 proyectos de cursos (Udemy, Platzi, Pluralsight, webinars).

> 🧭 **¿Vas a repasar Spring?** Empieza por [`ESTADO.md`](ESTADO.md): qué está listo, qué falta y dónde poner el foco.
> 📜 **¿Código heredado?** [`00-historia-y-evolucion.md`](00-historia-y-evolucion.md) (XML, `javax`, `WebSecurityConfigurerAdapter`…).
> 🎤 **¿Entrevista mañana?** [`00-guia-repaso-entrevista.md`](00-guia-repaso-entrevista.md) y el README de cada tema ("lo que se pregunta siempre").
> 🗺️ Plan y decisiones: [`PLAN-REESTRUCTURA.md`](PLAN-REESTRUCTURA.md) · Resúmenes teóricos: repo `software-engineering` → `frameworks/spring-boot/`.

## Mapa
```mermaid
graph TD
    R["Spring Learning Lab"] --> C["01 core-ioc-di<br/>DI, scopes, AOP"]
    R --> W["02 web-rest<br/>REST, validación, errores"]
    R --> D["03 data<br/>JPA, N+1, transacciones"]
    R --> S["04 security<br/>JWT, roles, método"]
    R --> F["05 webflux<br/>reactivo, R2DBC"]
    R --> CL["06 cloud-microservicios<br/>resiliencia, trazas, probes"]
    R --> M["07 mensajeria-batch<br/>Kafka, Batch"]
    R --> MO["08 modulith<br/>monolito modular"]
    R --> AI["09 ia<br/>Spring AI, MCP"]
    R --> E["10 explorar<br/>proyectos de nicho"]
    R --> P["pocs<br/>solo las fuertes"]
```

## Proyectos
| Tema | Proyecto | Qué demuestra | Pruebas |
|---|---|---|---|
| [`01-core-ioc-di`](01-core-ioc-di) | [`core-ioc-di`](01-core-ioc-di/core-ioc-di) | DI por constructor, `@Primary`/`@Qualifier`, scopes, ciclo de vida, `@ConfigurationProperties`, `@Conditional`, **AOP** y su trampa | 11 |
| [`02-web-rest`](02-web-rest) | [`web-rest`](02-web-rest/web-rest) | Rutas, validación, códigos HTTP, `ProblemDetail`, CORS, multipart, OpenAPI | 8 |
| [`03-data`](03-data) | [`jpa-orders`](03-data/jpa-orders) | **N+1** y 3 arreglos, proyecciones, paginación offset/keyset, `@Transactional`, `@Embeddable`, auditoría | 9 |
| [`04-security`](04-security) | [`security-jwt`](04-security/security-jwt) | Basic → JWT → roles → `@PreAuthorize` → CORS → 401/403 | 7 |
| [`05-webflux`](05-webflux) | [`webflux-reactive`](05-webflux/webflux-reactive) | `Mono`/`Flux`, R2DBC, SSE, `retryWhen`+`timeout`+fallback, `StepVerifier` | 12 |
| [`06-cloud-microservicios`](06-cloud-microservicios) | [`resilience-observability`](06-cloud-microservicios/resilience-observability) | Los 5 errores de microservicios: timeouts, reintentos, circuit breaker, trazas, probes | 6 |
| [`07-mensajeria-batch`](07-mensajeria-batch) | [`batch-etl`](07-mensajeria-batch/batch-etl) · [`kafka-demo`](07-mensajeria-batch/kafka-demo) (por migrar) | Spring Batch (chunk, skip, filter) · Kafka | 1 |
| [`08-modulith-arquitectura`](08-modulith-arquitectura) | [`modulith-shop`](08-modulith-arquitectura/modulith-shop) | Módulos por eventos, `verify()`, diagramas generados | 5 |
| [`09-ia`](09-ia) | `demo`, `mcp-sprind-ia` | Spring AI y servidor MCP | — |
| [`10-explorar`](10-explorar) | — | Índice de proyectos de nicho (SOAP, Integration, Shell…) | — |
| [`pocs`](pocs) | `back-end-cuenta-bancaria`, `PocEcommerce` | Solo POCs fuertes | — |

## Cómo correr un proyecto
```sh
sdk env install        # una vez: instala las versiones de .sdkmanrc (Java 21, Maven, Gradle) con SDKMAN
cd 03-data/jpa-orders
./gradlew test         # cada proyecto trae su wrapper de Gradle
```

## Reglas del repo
- **Un proyecto por tema, no por clase.** Los talleres partidos en pasos se funden en un solo proyecto.
- **Cada proyecto lleva README** con qué hace, diagrama, archivos clave, conceptos y limitaciones ([`PLAN` §1a](PLAN-REESTRUCTURA.md)).
- **Pruebas que enseñan**: cada lección tiene una prueba que la demuestra.
- Lo obsoleto no se conserva como código: queda en la historia y en el tag `pre-reestructura`.
