# modulith-shop — un monolito modular con Spring Modulith

**Qué es:** una tienda con tres módulos (**pedidos, inventario, notificaciones**) en **un solo despliegue**, que se hablan por **eventos** y cuyos límites **se verifican con una prueba**. Es la alternativa sensata a "microservicios desde el día uno".

| | |
|---|---|
| **Versiones** | Spring Boot 4.2.0 · Spring Modulith 2.2.0 · Java 21 · H2 · Gradle (wrapper) |
| **Corre con** | `./gradlew test` (**5 pruebas ✅**); los diagramas salen en `build/spring-modulith-docs/` |
| **Tema** | [`../README.md`](../README.md) |

## 🍎 Con la frutería
Una frutería con **tres mostradores** en el mismo local: ventas, almacén y avisos. Ventas no entra al almacén a mover cajas: **grita "¡pedido!"** (un evento) y quien le interese **reacciona** (el almacén descuenta, avisos escribe al cliente). Los mostradores tienen **puertas con cerradura** y una **inspección** (la prueba `verify()`) que falla si alguien se cuela por la puerta trasera.

## Arquitectura
```mermaid
graph LR
    subgraph "Un solo despliegue"
        O["orders<br/>OrderService (API pública)<br/>OrderPlaced (evento público)"]
        I["inventory<br/>InventoryService (API)<br/>StockUpdater (interno)"]
        N["notifications<br/>NotificationLog (API)<br/>OrderNotifier (interno)"]
    end
    O -- "OrderPlaced" --> I
    O -- "OrderPlaced" --> N
    O -.->|"se guarda al publicar"| R[("Registro de eventos<br/>(tabla en BD)")]
```
`orders` **no conoce** a `inventory` ni a `notifications`: solo publica el hecho. Es el mismo patrón de la [arquitectura hexagonal](../../../software-engineering/software-architectures/hexagonal-architecture.md), pero entre módulos.

### Qué pasa al hacer un pedido
```mermaid
sequenceDiagram
    participant C as Cliente
    participant O as OrderService
    participant R as Registro de eventos
    participant I as StockUpdater
    participant N as OrderNotifier
    C->>O: place("pera", 3) [transacción]
    O->>R: publica OrderPlaced (guardado)
    O-->>C: id del pedido (sin esperar)
    R-->>I: tras el commit (asíncrono)
    R-->>N: tras el commit (asíncrono)
    I->>I: stock 10 → 7
    N->>N: "Pedido … confirmado"
```

## Qué demuestra cada prueba
| Prueba | Lección |
|---|---|
| `detectsTheThreeModules` | Cada subpaquete directo del paquete principal es un módulo |
| `architectureIsRespected` | `modules.verify()` **falla** si un módulo usa clases internas de otro o hay ciclos |
| `generatesDiagrams` | Diagramas C4/PlantUML generados **desde el código real** |
| `OrdersModuleTests` | `@ApplicationModuleTest` + `Scenario`: se prueba un módulo **aislado** (la prueba debe estar en el paquete del módulo) |
| `ShopFlowTests` | Flujo completo: un pedido descuenta stock y notifica, sin acoplar los módulos |

## Archivos clave
| Archivo | Para qué |
|---|---|
| `orders/OrderService.java`, `OrderPlaced.java` | API pública y evento del módulo |
| `inventory/StockUpdater.java` | Listener **package-private** con `@ApplicationModuleListener` |
| `notifications/OrderNotifier.java` | Otro listener del mismo evento |
| `ModularityTests.java` | `verify()` y generación de diagramas |
| `application.yml` | Registro de eventos en BD (`spring.modulith.events.jdbc`) |

## Conceptos que practica (repaso de entrevista)
Monolito modular frente a microservicios · módulo = subpaquete · API pública frente a interior privado · comunicación por **eventos** · `@ApplicationModuleListener` (asíncrono + transaccional + tras el commit) · **registro de eventos** (tipo outbox: no se pierde un evento si falla un listener) · `ApplicationModules.verify()` · `@ApplicationModuleTest` · documentación generada.

## Cuándo elegirlo
Un dominio que aún se está entendiendo, un equipo pequeño y la posibilidad de **separar un módulo en servicio más tarde** sin reescribir. Si ya hay equipos y escalas independientes, microservicios.

## Pendiente
Mostrar un **límite roto** que `verify()` detecte (prueba con fixture) · `@NamedInterface` y módulos abiertos · publicar eventos a Kafka/AMQP (`@Externalized`) · reintento de eventos fallidos (`IncompleteEventPublications`) · persistencia real con `03-data`.
