# jpa-orders — Spring Data JPA con pruebas que cuentan consultas

**Qué es:** un mini sistema de pedidos para una frutería, hecho para **entender JPA con evidencia**: cada problema típico (N+1, transacciones, paginación) tiene una prueba que lo demuestra y otra que muestra su arreglo.

| | |
|---|---|
| **Versiones** | Spring Boot 4.2.0 · Hibernate 7 · Java 21 · H2 en memoria · Gradle (wrapper) |
| **Corre con** | `./gradlew test` (**9 pruebas ✅**) — no tiene web a propósito: el foco es la capa de datos |
| **Tema** | [`../README.md`](../README.md) |

## 🍎 Con la frutería
Un pedido lleva un cliente y varias líneas (fruta y cantidad). Si para pintar 100 pedidos el sistema **va al almacén una vez por cada cliente** en vez de pedir todo junto, tarda 101 viajes: ese es el **N+1**. Y si al vender dos frutas la segunda no alcanza, **no se puede quedar la primera ya descontada**: todo o nada (**transacción**).

## Modelo
```mermaid
classDiagram
    class Customer { Long id; String name }
    class Address { street; city; postalCode; country }
    class Order { Long id; OrderStatus status; Instant createdAt }
    class OrderItem { OrderItemId id; int quantity; BigDecimal unitPrice }
    class Product { Long id; String name; BigDecimal price; int stock }
    Customer *-- Address : "@Embedded (value object)"
    Order "many" --> "1" Customer : LAZY
    Order "1" *-- "many" OrderItem : cascade + orphanRemoval
    OrderItem "many" --> "1" Product : LAZY
    note for OrderItem "@EmbeddedId (orderId, productId) con @MapsId"
```

## Qué demuestra cada prueba
| Prueba | Lección |
|---|---|
| `nPlusOne_lazyCustomerCostsOneQueryPerOrder` | Con `LAZY`, leer el cliente de 5 pedidos cuesta **1 + 5 consultas** |
| `entityGraph_fixesNPlusOne` | `@EntityGraph(attributePaths = "customer")` → **1 consulta** |
| `joinFetch_fixesNPlusOne` | `JOIN FETCH` en JPQL → **1 consulta** |
| `projection_isOneQueryAndNoEntities` | Un `record` (`OrderSummary`) con `select new ...` → 1 consulta y sin cargar entidades (lo mejor para listados) |
| `embeddable_isQueryableByNestedField` | `findByAddressCity` navega por el `@Embeddable` ([data clump resuelto](../../../software-engineering/clean-code/code-smells-data-clumps.md)) |
| `auditing_fillsCreatedAt` | `@EnableJpaAuditing` + `@CreatedDate` |
| `pagination_offsetGivesTotalsAndKeysetGivesNext` | `Page` (offset, con totales) frente a **keyset** (cursor por id, estable y rápido) |
| `OrderServiceRollbackTests` | `@Transactional`: si falla el 2.º producto, **no queda pedido ni stock descontado**; si todo va bien, se confirma |

> Cómo se cuentan las consultas: `hibernate.generate_statistics=true` y `Statistics.getPrepareStatementCount()`, tras `em.flush(); em.clear()` para vaciar la caché de sesión.

## Archivos clave
| Archivo | Para qué |
|---|---|
| `customer/Address.java`, `Customer.java` | `@Embeddable` (`record`) + `@Embedded` |
| `order/Order.java`, `OrderItem.java`, `OrderItemId.java` | Relaciones `LAZY`, cascada, clave compuesta |
| `order/OrderRepository.java` | Consultas derivadas, `@EntityGraph`, `JOIN FETCH`, proyección, `Page`, keyset |
| `order/OrderService.java` | `@Transactional` y su trampa de la autoinvocación |
| `JpaOrdersTests.java`, `OrderServiceRollbackTests.java` | Las pruebas de arriba |

## Conceptos que practica
Entidades y relaciones · `LAZY`/`EAGER` · N+1 y sus 3 arreglos · proyecciones · paginación (offset y keyset) · `@Transactional` (rollback, `RuntimeException` vs *checked*, autoinvocación) · `@Embeddable`/`@EmbeddedId` · auditoría · `open-in-view: false` · `BigDecimal` para dinero.

## Limitaciones y siguientes pasos
- H2 en memoria: en real, PostgreSQL con **Testcontainers** (requiere Docker) y migraciones con **Flyway**.
- Falta: bloqueo optimista (`@Version`), `Specification`/criterios dinámicos, caché de segundo nivel, y **Redis** (`@Cacheable`).
- `@DataJpaTest` envuelve cada prueba en una transacción: por eso el rollback se prueba aparte con `@SpringBootTest`.

## Antes → ahora
[`../../00-historia-y-evolucion.md`](../../00-historia-y-evolucion.md#8-persistencia)
