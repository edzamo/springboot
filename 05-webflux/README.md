# 05 · WebFlux y programación reactiva

**Prioridad B** (según el área; es un diferenciador si el puesto usa reactivo).

## Proyectos y guías
| Qué | Descripción | Estado |
|---|---|---|
| [`webflux-reactive/`](webflux-reactive/) | Controlador anotado y funcional, R2DBC, SSE, `timeout`/`retryWhen`/fallback, `StepVerifier`. **12 pruebas** | ✅ |
| [`GUIA-MAESTRA-ENTREVISTA.md`](GUIA-MAESTRA-ENTREVISTA.md) | Guía larga (549 líneas) de IoC, Boot, WebFlux y preguntas de entrevista (conservada del repo anterior) | 📖 referencia |
| [`../../software-engineering/frameworks/spring-boot/`](../../software-engineering/frameworks/spring-boot) | Resúmenes: `webflux.md`, `webflux-operators.md`, `webflux-advanced.md` | 📖 |

## Lo que se pregunta siempre
| Pregunta | Respuesta corta |
|---|---|
| ¿Mono o Flux? | 0..1 frente a 0..N |
| ¿Qué pasa si no te suscribes? | **Nada**: es perezoso (cold) |
| `map` o `flatMap` | `map`: transformación síncrona; `flatMap`: el paso siguiente es asíncrono |
| ¿Por qué no `.block()`? | Bloquea el hilo del event loop y anula el beneficio |
| ¿Cuándo reactivo y cuándo MVC? | Reactivo: mucha concurrencia de I/O, streaming, todo no bloqueante. MVC con virtual threads cubre muchos casos |

## Pendiente
Mongo reactivo, `WebClient`, Cloud Stream, Kotlin/corrutinas, comparación con virtual threads.
