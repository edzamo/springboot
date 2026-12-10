# resilience-observability — los 5 errores de microservicios, corregidos y probados

**Qué es:** un servicio que llama a un "servicio de pagos" y se protege de que se porte mal. Cada uno de los 5 errores clásicos tiene su corrección y **una prueba que lo demuestra** contra un servidor HTTP falso que puede ser lento, caído o inestable a voluntad.

| | |
|---|---|
| **Versiones** | Spring Boot 4.2.0 · Spring Framework 7 · Java 21 · Resilience4j 2.4.0 · Gradle (wrapper) |
| **Corre con** | `./gradlew test` (**6 pruebas ✅**) |
| **Teoría y analogía** | [`resiliencia-y-operacion.md`](../../../software-engineering/frameworks/spring-boot/resiliencia-y-operacion.md) |

## 🍎 Con la frutería
El **proveedor de peras** (el servicio de pagos) a veces tarda, a veces falla. Sin protección, tu cajero se queda esperando con la fila creciendo. Aquí: le pones un **límite de espera** (timeout), **reintentas un par de veces con pausa creciente**, y si el proveedor sigue caído **dejas de llamarlo** (circuit breaker) y ofreces "hoy no hay peras, pendiente". Además cada pedido lleva un **número de ticket** (traceId) y el jefe puede preguntar si el cajero está **vivo** y **listo para atender** (probes).

## Arquitectura
```mermaid
graph LR
    C["Cliente"] --> TC["TraceController<br/>/trace"]
    C --> S["PaymentsService"]
    S -->|"@Retryable<br/>maxRetries 3, backoff"| CL["PaymentsClient<br/>RestClient + timeouts"]
    S -->|"CircuitBreaker<br/>+ fallback"| CL
    CL -->|"HTTP"| P["Servicio de pagos<br/>(falso en las pruebas)"]
    A["/actuator/health/liveness<br/>/readiness"] -.-> K["Kubernetes"]
    T["Micrometer Tracing<br/>(OpenTelemetry)"] -.->|"traceId en cada log"| TC
```

### Estados del circuit breaker
```mermaid
stateDiagram-v2
    [*] --> Cerrado
    Cerrado --> Abierto: ≥ 50 % de fallos en 4 llamadas
    Abierto --> SemiAbierto: pasan 30 s
    SemiAbierto --> Cerrado: las pruebas funcionan
    SemiAbierto --> Abierto: las pruebas fallan
```

## Los 5 errores y su prueba
| # | Error | Corrección | Prueba |
|---|---|---|---|
| 1 | Llamadas HTTP sin timeout | `spring.http.clients.connect-timeout` / `read-timeout` y el `RestClient.Builder` **de Boot** | `slowRemote_isCutByTheReadTimeout`: el servidor tarda 2 s, el cliente corta en < 1,5 s |
| 2 | Reintentos sin límite ni backoff | `@Retryable(maxRetries = 3, delay = 10, multiplier = 2)` del núcleo + `@EnableResilientMethods` | `retry_recoversFromTransientFailures` (3 llamadas) y `retry_givesUpAfterTheLimit` (4 llamadas y se rinde) |
| 3 | Sin circuit breaker | Resilience4j (API directa) con ventana de 4 y umbral de 50 % + fallback | `circuitBreaker_opensAndStopsCallingTheDeadService`: tras abrir, el servicio caído **ya no recibe llamadas** |
| 4 | Sin trazas entre servicios | `spring-boot-starter-opentelemetry` + `management.tracing` + patrón de log con `traceId` | `traceId_isPresentInTheRequest`: 32 hex en el MDC |
| 5 | Un solo `/health` | `management.endpoint.health.probes.enabled=true` | `livenessAndReadiness_areSeparateEndpoints` |

## Qué hay en cada archivo
| Archivo | Para qué |
|---|---|
| `PaymentsClient.java` | `RestClient` creado con el **builder de Boot** (hereda timeouts y trazas) |
| `PaymentsService.java` | `@Retryable` y circuit breaker con fallback |
| `TraceController.java` | Muestra el `traceId` del MDC |
| `ResilienceApplication.java` | `@EnableResilientMethods` |
| `application.yml` | Timeouts, probes, muestreo de trazas, patrón de log |
| `ResilienceTests.java` | Servidor falso (`com.sun.net.httpserver`) con modos OK, lento, caído e inestable |

## Hallazgos reales de Boot 4 (comprobados con este proyecto)
- La propiedad de timeouts es **`spring.http.clients.*`** (en Boot 3.4 era `spring.http.client.*`). La antigua **no da error: simplemente no aplica**, y no hay timeout.
- `RestClient.Builder` viene en **`spring-boot-starter-restclient`**, ya no con `webmvc`.
- `@Retryable` y `@EnableResilientMethods` están en `org.springframework.resilience.annotation` (núcleo, sin Spring Retry).
- El circuit breaker **no** viene en el núcleo: se usa Resilience4j (aquí su API pura, sin starter; integrarlo vía Spring Cloud CircuitBreaker es el siguiente paso).

## Limitaciones y pendiente
- El breaker se construye a mano; en un servicio real se registra por dependencia y se exponen sus métricas.
- Falta: `@ConcurrencyLimit` (bulkhead) con prueba, métricas del breaker en Actuator, exportar trazas a un colector (Jaeger/Tempo), `startupProbe` y apagado ordenado (`server.shutdown=graceful`).
- Probes de **Kubernetes**: ver `ws-devops/02-kubernetes` (apunte 19).
