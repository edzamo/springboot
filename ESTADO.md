# Estado de la reestructura y mapa de repaso de Spring

> **Para qué sirve:** cuando quieras volver a repasar Spring, **empieza aquí**. Te dice qué ya está hecho, qué falta aprender y dónde poner el foco. Se actualiza al cerrar cada tema.
> Plan detallado y decisiones: [`PLAN-REESTRUCTURA.md`](PLAN-REESTRUCTURA.md) · Lo obsoleto: [`00-historia-y-evolucion.md`](00-historia-y-evolucion.md) · Versión base: **Spring Boot 4.2.0 + Java 21** (4.2.0 es la última publicada en Maven Central al 10-dic-2026). Estándar de documentación: `PLAN` §1a.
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
| Core, beans, DI, AOP | ✅ base / ⏳ ampliar | [`01-core-ioc-di/`](01-core-ioc-di/) (`core-ioc-di`, 15 pruebas) | Eventos, `BeanPostProcessor`, perfiles, dependencias circulares | A |
| Web / REST | ✅ base / ⏳ ampliar | [`02-web-rest/`](02-web-rest/) (`web-rest`, 8 pruebas) | Capa de servicio + hexagonal, `RestClient`, validaciones propias, HATEOAS | A |
| Data (JPA) | ✅ base / ⏳ ampliar | [`03-data/`](03-data/) (`jpa-orders`, Boot 4.2, 9 pruebas) | Testcontainers + Flyway, `@Version`, Specification, Redis/caché | A |
| Security | ✅ base / ⏳ ampliar | [`04-security/`](04-security/) (`security-jwt`, Boot 4.2, 7 pruebas) | Usuarios en BD, OAuth2 login, Authorization Server, filtro JWT propio | A 🎯 |
| Testing | 🟡 | disperso | Slices, MockMvc, Testcontainers, `StepVerifier` | A |
| Validation | 🟡 | básica | `@Constraint` propios, grupos | A |
| Config (`@Value`, perfiles, Config Server) | 🟡 | disperso | Repasar | A |
| WebFlux / R2DBC | ✅ base / ⏳ ampliar | [`05-webflux/`](05-webflux/) (`webflux-reactive`, 12 pruebas + guía de entrevista) | Mongo reactivo, `WebClient`, Kotlin/corrutinas, comparación con virtual threads | B |
| Kafka | 🟡 | `07-mensajeria-batch/kafka-demo` (Boot 2.7) | Migrar a Boot 4.2; errores, reintentos, DLQ | A/B |
| AMQP (RabbitMQ) | ❌ | — | Exchanges, ack, DLQ (teoría: [`../software-engineering/messaging-streaming/rabbitmq.md`](../software-engineering/messaging-streaming/rabbitmq.md)) | B |
| Batch | ✅ base | [`07-mensajeria-batch/batch-etl`](07-mensajeria-batch/batch-etl) (1 prueba de flujo completo) | `retry`, reinicio, particionado, listeners | B |
| Cloud: resiliencia y observabilidad | ✅ base | [`06-cloud-microservicios/resilience-observability`](06-cloud-microservicios/resilience-observability) (6 pruebas) | Gateway, Config Server, bulkhead, exportar trazas | B |
| Redis / Caching | ❌ | — | `@Cacheable`, Redis | B |
| Modulith | ✅ base | [`08-modulith-arquitectura/modulith-shop`](08-modulith-arquitectura/modulith-shop) (5 pruebas) | Límite roto detectado, `@Externalized` a Kafka | B |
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
| 10-dic-2026 | **`04-security/security-jwt`** creado (Boot 4.2.0, Java 21, 7 pruebas en verde) con README de tema y de proyecto (diagramas Mermaid); `spring-security/` retirado |
| 10-dic-2026 | Rescatados del borrado de `spring-security/` (eran apps aparte): `pizzeria-data-jpa` → `03-data/`, `PocEcommerce` → `pocs/`, PDF de seguridad → `04-security/`. **Lección:** inspeccionar la carpeta completa antes de retirarla |
| 10-dic-2026 | **`03-data/jpa-orders`** (Boot 4.2, 9 pruebas: N+1, transacciones, paginación, `@Embeddable`, auditoría). Regla nueva en `PLAN` §1b: consolidar por tema y POCs → estudio |
| 10-dic-2026 | **`01-core-ioc-di/core-ioc-di`** (DI, scopes, ciclo de vida, config, AOP; 11 pruebas); `spring-basic/` retirado. Entorno fijado con `.sdkmanrc` y Maven 3.10.2 instalado vía SDKMAN |
| 10-dic-2026 | **`02-web-rest/web-rest`** (API completa, 8 pruebas) fundiendo `spring-boot-mvc` y `spring-documentation` (~84 proyectos de taller) |
| 10-dic-2026 | **`05-webflux/webflux-reactive`** (12 pruebas) fundiendo `spring-webflux` (26 proyectos); guía de 549 líneas conservada |
| 10-dic-2026 | **`06-cloud-microservicios/resilience-observability`** (6 pruebas): los 5 errores del post, comprobados. Hallazgo: en Boot 4 los timeouts son `spring.http.clients.*`; nota de `software-engineering` corregida |
| 10-dic-2026 | POCs depuradas: `demoKafka` → `07-mensajeria-batch/kafka-demo`; 4 retiradas; quedan 2 en `pocs/` |
| 10-dic-2026 | **`08-modulith-arquitectura/modulith-shop`** (5 pruebas) y **`07-mensajeria-batch/batch-etl`** (Spring Batch 6) |
| 10-dic-2026 | **Cierre de la reestructura:** README raíz nuevo (mapa + tabla de proyectos), `00-guia-repaso-entrevista.md` (README anterior conservado), `09-ia/README.md`, inventario borrado |
| 10-dic-2026 | Escrita `00-historia-y-evolucion.md` (XML → anotaciones, `javax` → `jakarta`, Security, resiliencia, Java) |
| 10-dic-2026 | Rama `feature/architecture-diagrams-and-modern-java`: **`01-core-ioc-di` con diagramas UML (componentes, clases, 2 secuencias), tabla diagrama→código, "antes → ahora" y Java 21 aplicado** (15 pruebas). Plantilla para los demás proyectos |

## Qué sigue (cola de trabajo, un tema por sesión)
| # | Tema | Resultado | Después se borra |
|---|---|---|---|
| 1 | `04-security` | ✅ hecho (10-dic): proyecto Boot 4.2 + READMEs | ✅ `spring-security/` borrado |
| 2 | `03-data` | ✅ hecho (10-dic): `jpa-orders` con 9 pruebas; pizzería retirada | ✅ |
| 3 | `01-core-ioc-di` (con AOP) | ✅ hecho (10-dic): 15 pruebas; `spring-basic/` retirado | ✅ |
| 4 | `02-web-rest` | ✅ hecho (10-dic): 8 pruebas; `spring-boot-mvc/` y `spring-documentation/` retirados | ✅ |
| 5 | `07-mensajeria-batch` | Kafka, AMQP, Batch | — |
| 6 | `06-cloud` | 🟡 resiliencia y observabilidad ✅ (10-dic); faltan Gateway y Config Server | — |
| 7 | `05-webflux` | ✅ hecho (10-dic): 12 pruebas; `spring-webflux/` retirado | ✅ |
| 8 | `08-modulith` ✅ (10-dic), `10-explorar` ✅ (índice); `09-ia` madurar ⏳ | — | — |
| 9 | Cierre | ✅ README raíz nuevo, guía de entrevista conservada, `inventario-fase0.csv` borrado | ✅ |

> **Regla:** una carpeta vieja se borra **solo cuando su reemplazo ya existe y compila**. Mientras tanto sigue como referencia.

## Decisiones pendientes
- [x] Versión base: Boot 4.2.0 + Java 21 (confirmada).
- [ ] POCs en `pocs/`: ¿cuáles usas de verdad? (Oauth2AutenticationServer, back-end-cuenta-bancaria, billing-security, conference-demo, demoKafka, patient-data)
- [ ] ¿Qué es "Create Hub" en tu lista de proyectos de spring.io?
- [ ] PDFs de resumen (`resumenSpringBoot5.pdf`, `resumenSprinCore5.pdf`): ¿se conservan?

## Cómo repasar (rutas cortas)
- **Entrevista en 1 hora:** `README.md` §2 (Q&A) + `PLAN` §14 (beans y Security).
- **Leer código heredado:** [`00-historia-y-evolucion.md`](00-historia-y-evolucion.md).
- **Producción:** [`../software-engineering/frameworks/spring-boot/resiliencia-y-operacion.md`](../software-engineering/frameworks/spring-boot/resiliencia-y-operacion.md).
