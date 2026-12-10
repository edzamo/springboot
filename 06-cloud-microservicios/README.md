# 06 · Cloud y microservicios

**Prioridad B.** Resiliencia, observabilidad y las piezas de Spring Cloud.

## Proyectos
| Proyecto | Qué hace | Estado |
|---|---|---|
| [`resilience-observability/`](resilience-observability/) | Timeouts, `@Retryable`, circuit breaker, trazas y probes, con servidor falso en las pruebas. **6 pruebas** | ✅ |
| [`spring-cloud-function/`](spring-cloud-function/) | Funciones portables (HTTP, mensajería, serverless) | 🟡 Boot 3.3: migrar y añadir README |
| `gateway/` | Spring Cloud Gateway (rutas, filtros, límite de tasa) | ⏳ |
| `config-server/` | Configuración centralizada | ⏳ |

## Lo que se pregunta siempre
| Pregunta | Respuesta corta |
|---|---|
| Servicio downstream lento y se agotan los hilos | Timeouts + bulkhead + circuit breaker con fallback |
| ¿Por qué no reintentar siempre? | Duplicados si no es idempotente; amplificación |
| ¿Liveness o readiness? | Liveness: ¿está vivo? (solo lo interno). Readiness: ¿puede atender? (dependencias) |
| ¿Cómo sigues una petición entre servicios? | `traceId` propagado + trazas centralizadas |

Ver también: [`../../software-engineering/microservices-patterns/`](../../software-engineering/microservices-patterns).
