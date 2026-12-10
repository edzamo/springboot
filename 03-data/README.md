# 03 · Spring Data

**Foco de repaso (prioridad A).** Persistencia con JPA: lo que más se pregunta y donde más rendimiento se pierde.

## Proyectos
| Proyecto | Qué hace | Estado |
|---|---|---|
| [`jpa-orders/`](jpa-orders/) | N+1 y sus arreglos, proyecciones, paginación offset/keyset, `@Transactional`, `@Embeddable`, auditoría, clave compuesta. **9 pruebas** | ✅ |

## Lo que se pregunta siempre
| Tema | Dónde se ve |
|---|---|
| N+1 y cómo evitarlo | `jpa-orders` (pruebas que cuentan consultas) |
| `@Transactional`: rollback, propagación, aislamiento, autoinvocación | `OrderService` + `OrderServiceRollbackTests` |
| `LAZY` frente a `EAGER` | `Order`/`OrderItem` |
| Proyecciones y DTO | `OrderSummary` |
| Paginación (offset frente a keyset) | `OrderRepository` |
| Value Objects con `@Embeddable` | `Address` |

## Pendiente
| Tema | Estado |
|---|---|
| Testcontainers + PostgreSQL + Flyway | ⏳ |
| Bloqueo optimista (`@Version`), `Specification` | ⏳ |
| Caché y Redis (`@Cacheable`) | ⏳ |
| R2DBC (reactivo) | se verá en `05-webflux` |

> Del curso de la pizzería (Platzi, Boot viejo con MySQL) se aprovechó lo transferible (clave compuesta, auditoría, proyecciones y paginación) y se retiró. Sigue en el tag `pre-reestructura`: `spring-security/pizzeria-data-jpa-main`.
