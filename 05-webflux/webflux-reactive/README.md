# webflux-reactive — Spring WebFlux, Reactor y R2DBC en un solo proyecto

**Qué es:** un catálogo de productos **100 % no bloqueante**: controlador anotado y rutas funcionales, base de datos reactiva (R2DBC), eventos en streaming (SSE) y la receta de resiliencia de Reactor (`timeout` + `retryWhen` + fallback), todo probado con `StepVerifier` y `WebTestClient`. Reemplaza a los ~26 proyectos de curso (Reactor puro, RxJava, Mongo, R2DBC, Pluralsight, Udemy…).

| | |
|---|---|
| **Versiones** | Spring Boot 4.2.0 · Java 21 · R2DBC + H2 en memoria · Gradle (wrapper) |
| **Corre con** | `./gradlew bootRun` · pruebas: `./gradlew test` (**12 pruebas ✅**) |
| **Tema** | [`../README.md`](../README.md) · guía de entrevista: [`../GUIA-MAESTRA-ENTREVISTA.md`](../GUIA-MAESTRA-ENTREVISTA.md) |

## 🍎 Con la frutería
En una tienda **bloqueante**, cada cajero atiende a un cliente y se queda **parado esperando** al proveedor. En la **reactiva**, el cajero deja el pedido anotado ("avísame cuando llegue") y **atiende a otro** mientras tanto: pocos cajeros atienden a muchísimos clientes. `Mono` es "una caja que llegará con **0 o 1** cosa" y `Flux`, "una cinta con **0 a N**". Y lo clave: **nada se mueve hasta que alguien se suscribe**.

## Arquitectura
```mermaid
graph LR
    C["Cliente"] --> NET["Netty<br/>(pocos hilos, event loop)"]
    NET --> A["ProductController<br/>(anotado) Mono / Flux"]
    NET --> F["PriceRoutes<br/>(funcional)"]
    A --> R["ProductRepository<br/>R2DBC"]
    F --> S["PricingService<br/>map · zip · flatMap<br/>timeout · retryWhen"]
    S --> R
    R --> DB[("H2 (R2DBC)")]
    A -.->|"text/event-stream"| C
```

## Qué demuestra cada prueba
| Prueba | Lección |
|---|---|
| `repository_streamsResults` | R2DBC devuelve `Flux`; `StepVerifier` verifica cada señal |
| `map_appliesTax` | `map`: transforma el valor (síncrono) |
| `zip_combinesTwoSources` | `zip`: espera a dos fuentes en paralelo |
| `flatMap_chainsAnotherAsyncStep` | `flatMap`: el siguiente paso es otro `Mono` |
| `emptyMono_whenMissing` | Un `Mono` vacío **no es un error** |
| `resilient_retriesThenSucceeds` | `retryWhen(Retry.backoff)` con `Mono.defer` reintenta de verdad |
| `resilient_fallsBackWhenAlwaysFailing` / `resilient_timeoutFallsBack` | `onErrorReturn`: valor alterno si falla o tarda demasiado |
| `WebTests`: anotado, 404, 201, funcional, SSE | `WebTestClient` sobre ambos estilos y el streaming |

## Archivos clave
| Archivo | Para qué |
|---|---|
| `product/ProductController.java` | Estilo **anotado** (`Mono`/`Flux`) + SSE |
| `config/PriceRoutes.java` | Estilo **funcional** (`RouterFunction`) |
| `pricing/PricingService.java` | Operadores: `map`, `zip`, `flatMap`, `timeout`, `retryWhen`, `onErrorReturn` |
| `product/ProductRepository.java` | `ReactiveCrudRepository` (R2DBC) |

## Conceptos que practica (repaso de entrevista)
`Mono` frente a `Flux` · cold frente a hot (nada ocurre sin `subscribe`) · operadores (`map`/`flatMap`/`zip`) · **`Mono.defer`** · `retryWhen` + backoff · `timeout` · manejo de errores · R2DBC · SSE · `StepVerifier` y `WebTestClient` · estilo anotado frente a funcional · **nunca bloquear** (`.block()` solo en pruebas).

## ¿Reactivo o virtual threads?
Con Java 21, los **virtual threads** (`spring.threads.virtual.enabled=true`) dan mucha de la escalabilidad del reactivo **con código bloqueante normal**. Reactivo sigue ganando cuando hay **streaming/backpressure** o toda la cadena es no bloqueante. Una comparación con prueba de carga está pendiente.

## Pendiente (viene de los proyectos retirados)
MongoDB reactivo · `WebClient` hacia otro servicio · Spring Cloud Stream + Kafka · microservicios reactivos (pedido/producto/usuario) · **Kotlin con corrutinas** (`suspend`, `Flow`, hoy solo en el tag) · RxJava y patrón Observer puro (curiosidad histórica) · prueba de carga reactivo frente a virtual threads.
