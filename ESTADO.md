# Estado de la reestructura y mapa de repaso de Spring

> **Para qué sirve:** cuando quieras volver a repasar Spring, **empieza aquí**. Te dice qué ya está hecho, qué falta aprender y dónde poner el foco. Se actualiza al cerrar cada tema.
> Plan detallado y decisiones: [`PLAN-REESTRUCTURA.md`](PLAN-REESTRUCTURA.md) · Lo obsoleto: [`00-historia-y-evolucion.md`](00-historia-y-evolucion.md) · Versión base propuesta: **Spring Boot 4.x + Java 21** (confirmar en spring.io).
>
> Leyenda: ✅ listo · 🟡 parcial / viejo, hay que rehacer · ❌ no existe aún · 🎯 foco recomendado

**Última actualización:** 10-dic-2026 · **Etapa:** A (limpieza) hecha; sigue B (reconstruir).

---

## 🎯 Foco recomendado ahora (en este orden)
1. **Spring Security**: la parte más preguntada y la más cambiada (`SecurityFilterChain`, JWT, resource server, seguridad por método).
2. **Spring Data JPA**: **no existe ninguna POC propia**; N+1, `@Transactional`, paginación, `@Embeddable`.
3. **Beans/inyección y AOP**: repaso de lo que se pregunta siempre (constructor, `@ConfigurationProperties`, proxies).
4. **Testing** (slices + Testcontainers): transversal; entra en cada proyecto nuevo.
5. **Resiliencia y observabilidad**: nota lista, falta el proyecto de práctica.

## Mapa de temas
| Tema | Estado | Dónde está hoy | Qué falta / foco | Prior. |
|---|---|---|---|---|
| Core, beans, DI | 🟡 | `spring-basic/` (32 proyectos viejos, XML) | 1 proyecto actual; AOP; `@ConfigurationProperties`. Historia: ya escrita | A |
| Web / REST | 🟡 | `spring-boot-mvc/` (66), `spring-documentation/` (18) | 1 proyecto REST con validación, `ProblemDetail`, CORS, upload, OpenAPI | A |
| Data (JPA) | ❌ | — (solo R2DBC en `spring-webflux/`) | **POC nueva**: JPA, transacciones, N+1, `@Embeddable`, paginación | A 🎯 |
| Security | 🟡 | `spring-security/` (28, Boot 2.x) | 1 proyecto actual + repaso de anotaciones (ver `PLAN` §14.2) | A 🎯 |
| Testing | 🟡 | disperso | Slices, MockMvc, Testcontainers, `StepVerifier` | A |
| Validation | 🟡 | básica | `@Constraint` propios, grupos | A |
| Config (`@Value`, perfiles, Config Server) | 🟡 | disperso | Repasar | A |
| WebFlux / R2DBC | 🟡 | `spring-webflux/` (26) | 1 proyecto + comparar con virtual threads | B |
| Kafka | 🟡 | `pocs/demoKafka` | Productor/consumidor, errores, reintentos, DLQ | A/B |
| AMQP (RabbitMQ) | ❌ | — | Exchanges, ack, DLQ (teoría: [`../software-engineering/messaging-streaming/rabbitmq.md`](../software-engineering/messaging-streaming/rabbitmq.md)) | B |
| Batch | ❌ | — (teoría en `software-engineering`) | Job/Step, chunk, skip/retry | B |
| Cloud: Gateway, Config, CircuitBreaker | 🟡 | `06-cloud-microservicios/` (solo Function) | Gateway, resiliencia, trazas, probes | B |
| Redis / Caching | ❌ | — | `@Cacheable`, Redis | B |
| Modulith | ❌ | — | Monolito modular, eventos, verificación de límites | B |
| AI (Spring AI) | 🟡 | `09-ia/` (demo + MCP) | Salidas estructuradas, tool calling, RAG, memoria, evaluación | B |
| Integration | ❌ | — | EIP | C |
| Web Services (SOAP) | ❌ | — | **Útil para banca con sistemas legados** | C |
| Shell / Web Flow | ❌ | — | README; Web Flow es legado | C |
| GraphQL, Authorization Server, HATEOAS, Vault… | ❌ | — | Bajo demanda | C |
| Kotlin (ejemplos comparados) | ❌ | 8 archivos viejos en WebFlux | 1 ejemplo por tema | transversal |
| Java 17/21 moderno (`record`, `sealed`, virtual threads) | ❌ | — | Aplicar al reconstruir | transversal |

Leyenda de prioridad: **A** se pide casi siempre · **B** según el área · **C** nicho. Detalle en `PLAN` §13.

## Qué se hizo
| Fecha | Acción |
|---|---|
| 10-dic-2026 | Tag local `pre-reestructura` (volver atrás con `git checkout pre-reestructura`) |
| 10-dic-2026 | Inventario de 217 proyectos (`inventario-fase0.csv`) |
| 10-dic-2026 | **Borrados 38 proyectos** (pares *Base* con su *Completo*) y 3 carpetas de Eclipse: **1.521 archivos** menos |
| 10-dic-2026 | Movidas: `spring-ia/` → `09-ia/`, `spring-cloud/` → `06-cloud-microservicios/`, `spring-learn-poc/` → `pocs/` (enlaces del README actualizados) |
| 10-dic-2026 | Escrita `00-historia-y-evolucion.md` (XML → anotaciones, `javax` → `jakarta`, Security, resiliencia, Java) |

## Qué sigue (cola de trabajo, un tema por sesión)
| # | Tema | Resultado | Después se borra |
|---|---|---|---|
| 1 | `04-security` | 1 proyecto Boot 4 + README de anotaciones | `spring-security/` (28) |
| 2 | `03-data` | POC nueva de JPA | — |
| 3 | `01-core-ioc-di` (con AOP) | 1 proyecto + repaso | `spring-basic/` (32) |
| 4 | `02-web-rest` | 1 proyecto REST | `spring-boot-mvc/` (66) y `spring-documentation/` (18) |
| 5 | `07-mensajeria-batch` | Kafka, AMQP, Batch | — |
| 6 | `06-cloud` | Gateway, resiliencia, observabilidad | — |
| 7 | `05-webflux` | 1 proyecto | `spring-webflux/` (26) |
| 8 | `08-modulith`, `09-ia` (madurar), `10-explorar` | — | — |
| 9 | Cierre | README raíz y resúmenes en `software-engineering` | `inventario-fase0.csv` |

> **Regla:** una carpeta vieja se borra **solo cuando su reemplazo ya existe y compila**. Mientras tanto sigue como referencia.

## Decisiones pendientes
- [ ] Versión base (Boot 4.x + Java 21): confirmar la última estable.
- [ ] POCs en `pocs/`: ¿cuáles usas de verdad? (Oauth2AutenticationServer, back-end-cuenta-bancaria, billing-security, conference-demo, demoKafka, patient-data)
- [ ] ¿Qué es "Create Hub" en tu lista de proyectos de spring.io?
- [ ] PDFs de resumen (`resumenSpringBoot5.pdf`, `resumenSprinCore5.pdf`): ¿se conservan?

## Cómo repasar (rutas cortas)
- **Entrevista en 1 hora:** `README.md` §2 (Q&A) + `PLAN` §14 (beans y Security).
- **Leer código heredado:** [`00-historia-y-evolucion.md`](00-historia-y-evolucion.md).
- **Producción:** [`../software-engineering/frameworks/spring-boot/resiliencia-y-operacion.md`](../software-engineering/frameworks/spring-boot/resiliencia-y-operacion.md).
