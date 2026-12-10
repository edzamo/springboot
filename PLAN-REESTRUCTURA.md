# Plan maestro de reestructura

> Objetivo: pasar de ~235 proyectos de cursos (Udemy, Platzi, Pluralsight, webinars) a **un repo pequeño con lo actual**, y dejar **lo obsoleto como historia en Markdown** (qué se hacía antes → qué se hace hoy). Sin carpeta `_archivo/`: el historial de git ya guarda el código viejo.
>
> Estado: **propuesta, sin ejecutar** (8-dic-2026). Secciones 1–7: reestructura de lo existente. Secciones 8–11: **lo que falta aprender** (roadmap). La ejecución se hace después. Las cifras salen de un escaneo de `pom.xml`/`build.gradle` y de `import`s, sin leer el código.

## 0. Revisión del plan (10-dic-2026)

**Veredicto:** el plan es sólido para *limpiar lo que existe*, pero **le faltaba cubrir el mapa completo de Spring** y el **repaso de lo que se pregunta afuera**. Se ajusta en este documento (§3 nueva estructura, §13–§15 nuevas) y queda listo para ejecutar.

| Parte del plan | Estado | Nota |
|---|---|---|
| §1 Reglas de decisión | ✅ Hecha | Se aplican en el inventario |
| §2 Diagnóstico por carpeta | ✅ Verificada con datos | Cifras actualizadas abajo |
| §3 Estructura destino | 🔁 **Reestructurada** | Faltaban Batch, mensajería, Modulith y proyectos de exploración |
| §4 MVC / §5 Resiliencia / §9 Kotlin / §10 Spring AI / §11 Java | ✅ Definidas | Sin cambios |
| §6 Fase 0 (tag + inventario) | ✅ **Ejecutada hoy** | Tag local `pre-reestructura` + `inventario-fase0.csv` |
| §6 Fases 1–4 | ⏳ Pendientes | Esperan tu OK sobre el inventario |
| §13 Mapa completo de Spring | 🆕 Nuevo | |
| §14 Repaso de entrevista | 🆕 Nuevo | |
| §15 Orden de ejecución actualizado | 🆕 Nuevo | Reemplaza a §12 |

**Cifras reales del inventario** (`inventario-fase0.csv`): **217 proyectos** de curso. Propuesta: **38 a borrar** (Base con su Completo, Eclipse, duplicados), **144 a condensar** en README, **26 a consolidar** (WebFlux), **3 a conservar** (`spring-cloud`, `spring-ia` ×2) y **6 a revisar** (POCs). Versiones: Boot 2.1 (88), 1.4 (27), 2.2 (11), 2.5/2.6 (14), solo 10 en 3.x; 58 sin versión detectable. En el código: **520 archivos con `javax`**, 50 con `WebSecurityConfigurerAdapter`, 45 XML de beans y 8 archivos Kotlin.

> El clasificador es automático y **grueso**: marca *"Base"* por el nombre de carpeta. Revisa el CSV antes de borrar (sobre todo lo que dice `BORRAR` y `REVISAR`).

---

## 1a. Estándar de documentación (regla de todo el repo)
Navegar debe sentirse como aprender: **índice → tema → proyecto**.
| Nivel | Archivo | Debe incluir |
|---|---|---|
| Repo | `README.md` + [`ESTADO.md`](ESTADO.md) | Mapa de carpetas y qué falta / dónde poner foco |
| Tema (`NN-tema/`) | `README.md` | Qué proyectos hay, **conceptos y anotaciones clave**, qué está cubierto y qué pendiente |
| Proyecto | `README.md` | Qué hace, versiones y cómo correrlo, **diagrama** (arquitectura y/o secuencia en Mermaid; UML de clases si hay dominio), tabla de endpoints o casos, **qué hay en cada archivo**, conceptos que practica, limitaciones a propósito y enlace a "antes → ahora" |
Ningún proyecto se da por terminado sin su README. Referencia: [`04-security/`](04-security/).

**Regla de diagramas (12-dic-2026): pocos, conceptuales, de junior a senior.**
- **2 a 4 diagramas por proyecto, máximo ~10 cajas cada uno, uno por pregunta.** Si no cabe, se divide o se quita; no se dibuja todo.
- Orden fijo: **1)** ejemplo mínimo y concreto ("¿quién crea a quién?", "¿por dónde viaja el dato?") que entiende un junior · **2)** cómo está armado (clases / componentes, con estereotipos Spring) para el mid · **3)** el flujo clave en secuencia (petición, transacción, token, evento…) para el senior/arquitecto.
- Siempre se distingue **lo que gestiona el framework (beans, estructura)** de **lo que viaja (datos, DTO)**.
- Cada diagrama termina en la tabla **"del diagrama al código"** (caja → clase real) y el proyecto tiene su **"Antes → ahora"**.
- Si falta un ejercicio que muestre el flujo, se crea; si el diagrama no coincide con el código, se corrige el diagrama o se avisa.

## 1b. Consolidar y dónde viven las POCs (decisión del 10-dic-2026)
- **Un proyecto por tema, no por clase.** Los talleres partidos en pasos (`OpenWebinar` 3.1, 3.3, 3.4…; `worshopOne`; "parte 1, parte 2…") se **funden en un solo proyecto** que recorre todo el temario. Los proyectos se nombran por el **tema o taller**, no por el número de clase.
- **Una POC solo sobrevive como POC si es algo fuerte e independiente** (arquitectura propia, varios servicios, caso de negocio). Si no, **baja al estudio de su tema**: p. ej. la POC de Kafka pasa a `07-mensajeria-batch/` como el ejemplo de Kafka.
- Lo que no entra en un proyecto consolidado se anota en el README del tema como *pendiente*; el código viejo queda en el tag `pre-reestructura`.

## 1. Reglas de decisión (valen para toda carpeta)
| Si el proyecto… | Acción |
|---|---|
| Es el ejercicio **final** de un tema vigente | **Reconstruir en la versión actual** (Boot 4.x) con tests, y conservar |
| Enseña algo que **cambió** (XML, `WebSecurityConfigurerAdapter`, `javax`, Hystrix…) | **Solo README**: tabla "antes → ahora" y un fragmento de código viejo. Sin proyecto |
| Es un paso intermedio, un `Base` (el `Completo` ya lo contiene) o está duplicado | **Borrar** |
| Se **reemplaza** por un proyecto nuevo que cubre el tema | Se borra al existir el reemplazo; lo que el nuevo **no** cubre queda anotado como *pendiente* en el README del tema, con el tag `pre-reestructura` como respaldo |
| Es de IDE (Eclipse `Servers`, `RemoteSystemsTempFiles`, `.iml`) o un artefacto generado | **Borrar** (el `.gitignore` ya lo debe cubrir) |
| Es una POC con valor real (negocio, Kafka, OAuth2 server) | **Migrar** si lo vas a usar; si no, README |

Antes de tocar nada: **tag de git** del estado actual (`pre-reestructura`) para poder volver.

## 2. Diagnóstico por carpeta
| Carpeta | Contenido | Versiones detectadas | Veredicto |
|---|---|---|---|
| `spring-basic/` | Spring Core de curso (30 pasos) + Platzi; **27 archivos XML de beans** | Sin Boot (Spring Framework "a pelo"); 1 proyecto en Boot 2.4 | **Condensar**. Un proyecto actual de IoC/DI por anotaciones y Java config. El XML pasa a una sección de historia |
| `spring-boot-mvc/` | 92 proyectos: `openWebinar` (≈45 clases), `worshopOne` (pares base/completo) | **Boot 1.4 (27)** y **2.1 (26)**; 61 archivos con `javax`, 14 con `WebSecurityConfigurerAdapter`; Eclipse | **Condensar casi todo**. 1 proyecto REST actual. El resto: historia y borrado |
| `spring-documentation/` | 11 pares Base/Completo: DTO, errores, `@ControllerAdvice`, CORS, upload, Swagger | Boot 2.1 (28); 50 con `javax` | **Fusionar** en el proyecto REST de arriba: cada tema pasa a ser un paquete o sección. Se borran los `Base` |
| `spring-security/` | 48 carpetas: Basic → JWT → OAuth2 (22 pares) | Boot 2.1/2.2 (45), 3.0 (2), 3.4 (1); **403 archivos con `javax`, 36 con `WebSecurityConfigurerAdapter`** | **Reconstruir 1 proyecto** actual (`SecurityFilterChain`, JWT con resource server, OAuth2). El resto: README de evolución |
| `spring-webflux/` | 26 proyectos: Reactor, RxJava, R2DBC, Mongo, Kotlin (8 `.kt`), Pluralsight, Udemy (3 servicios) | Mezcla Boot 2.5 → 3.3; 5 `pom.xml` sin parent | **Consolidar** en 1 proyecto reactivo actual (WebFlux + R2DBC). Reactor/RxJava puro: README. Kotlin: decidir si lo mantienes |
| `spring-cloud/` | `spring-cloud-function` | Boot 3.3 | **Migrar** a la versión actual y conservar |
| `spring-ia/` | `demo` y `mcp-sprind-ia` (hexagonal) | Boot **3.3** y **4.1** | **Conservar**; ya es lo más actual. Alinear el `demo` a 4.x |
| `spring-learn-poc/` | 6 POCs: cuenta bancaria, Kafka, billing-security, OAuth2 server, patient-data, conference | Boot 2.5–3.0 | **Revisar una por una**: migrar la que uses (Kafka, cuenta bancaria), el resto a README |

## 3. Estructura destino (10 carpetas; revisada el 10-dic-2026)
```
springboot/
├── README.md                       ← mapa + línea de tiempo corta
├── 00-historia-y-evolucion.md      ← XML → anotaciones → Java config → Boot; javax → jakarta;
│                                      WebSecurityConfigurerAdapter → SecurityFilterChain; Hystrix → Resilience4j
├── 01-core-ioc-di/                 ← beans, inyección por constructor, @Value → @ConfigurationProperties, AOP
├── 02-web-rest/                    ← MVC + REST, validación, errores (ProblemDetail), CORS, upload, OpenAPI
├── 03-data/                        ← Spring Data JPA, R2DBC, caching/Redis   (hoy: casi vacío → POC nueva)
├── 04-security/                    ← filtros, JWT, OAuth2 resource server, method security
├── 05-webflux/                     ← Reactor, WebClient, R2DBC; comparar con virtual threads
├── 06-cloud-microservicios/        ← Gateway, Config, resiliencia, observabilidad, OpenFeign/HTTP interface
├── 07-mensajeria-batch/            ← Kafka, AMQP (RabbitMQ), Spring Batch, Spring Integration
├── 08-modulith-arquitectura/       ← Spring Modulith (monolito modular) + hexagonal
├── 09-ia/                          ← Spring AI (demo + MCP)
├── 10-explorar/                    ← un README corto por proyecto de nicho (Shell, Web Services, Web Flow…)
└── pocs/                           ← solo las que valgan
```
Cada carpeta lleva **1 proyecto principal + README**; en `10-explorar/` solo se escribe código cuando el proyecto se vaya a usar de verdad. Meta: ~15–20 proyectos en vez de 217.

## 4. Sobre MVC (para no tirar lo útil)
Spring **MVC sigue vigente**: es la capa web de Boot. Lo que envejeció es **cómo se enseñaba**: controladores con vistas JSP/Thymeleaf y todo mezclado. Hoy el controlador es una capa **delgada** dentro de una arquitectura por capas o hexagonal ([`../software-engineering/software-architectures/`](../software-engineering/software-architectures)). Por eso: un solo proyecto REST bien estructurado, y la historia del MVC clásico en el README.

## 5. Lo nuevo: resiliencia
Se crea `06-cloud-microservicios/resiliencia-y-observabilidad/` con un servicio que reproduce los 5 errores y su corrección (timeouts, reintentos con backoff, circuit breaker, trazas, probes). Detalle en [`../software-engineering/frameworks/spring-boot/resiliencia-y-operacion.md`](../software-engineering/frameworks/spring-boot/resiliencia-y-operacion.md).

> ⚠️ Matiz: en Spring Framework 7 / Boot 4 **el reintento (`@Retryable`) y el límite de concurrencia (`@ConcurrencyLimit`) ya vienen en el núcleo**, pero el **circuit breaker sigue viniendo de Resilience4j** (vía Spring Cloud CircuitBreaker o su starter). Verificar con la versión exacta al construirlo.

## 6. Fases
| Fase | Qué | Coste |
|---|---|---|
| **0** | Tag `pre-reestructura` + `inventario.csv` con la acción propuesta por carpeta. Solo lectura | Bajo |
| **1** | Borrar lo evidente: IDE, duplicados exactos (por hash), `Base` con su `Completo` | Bajo, script |
| **2** | `00-historia-y-evolucion.md` (se escribe una vez, sirve a todo) | Medio |
| **3** | Un tema por sesión, en este orden: `04-security` → `02-web-rest` → `01-core` → `05-webflux` → `03-data` → `06-cloud` → pocs | Medio por tema |
| **4** | README raíz y resúmenes en `software-engineering/frameworks/spring-boot/` | Bajo |

**Para ahorrar tokens:** las migraciones mecánicas (`javax` → `jakarta`, versiones de Boot) las hace **OpenRewrite** localmente; solo se lee el código del proyecto que se conserva.

## 7. Decisiones pendientes
- [ ] Versión base: **Spring Boot 4.x + Java 21** (confirmar la última estable en spring.io).
- [x] Kotlin: **se mantiene como pista paralela** (ver §9), no como proyectos aparte.
- [ ] ¿Qué POCs de `spring-learn-poc/` tienen uso real?
- [ ] ¿Se conservan los PDF de resumen (`resumenSpringBoot5.pdf`, `resumenSprinCore5.pdf`)?

---

## 8. Lo que falta aprender (huecos de Spring)
Ordenado por retorno en entrevista y en el trabajo. Todo se construye **sobre la estructura nueva**, no sobre la vieja.

| Prioridad | Tema | Por qué | Destino | Ya hay resumen en `software-engineering` |
|---|---|---|---|---|
| 1 | **Testing**: slices (`@WebMvcTest`, `@DataJpaTest`), MockMvc, `StepVerifier`, **Testcontainers** | Es lo que más se pregunta y toca todos los proyectos | transversal: cada proyecto trae sus tests | parcial (`webflux-advanced.md` §5, `tdd/`) |
| 2 | **Resiliencia y observabilidad**: timeouts, retry, circuit breaker, Micrometer Tracing, probes | Producción real; ya tiene nota | `06-cloud-microservicios/` | ✅ `resiliencia-y-operacion.md` |
| 3 | **AOP** (`@Aspect`, `@Around`, proxies) | Explica cómo funcionan `@Transactional`, `@Cacheable` y Security; y la trampa de la autoinvocación | `01-core/` | ❌ |
| 4 | **Spring Batch** | ETL y procesos masivos; es común en banca | `06-cloud-microservicios/batch/` | ✅ `spring-batch.md` (solo teoría; falta práctica) |
| 5 | **Spring AI** (madurar) | Ver §10 | `07-ia/` | parcial (`ai-engineering/`) |
| 6 | **Caching** (`@Cacheable`, Redis) | "¿Cómo lo aceleras?" | `03-data/` | parcial (Redis en `cloud/azure/`) |
| 7 | **Spring Cloud**: Gateway, Config Server, descubrimiento | El resto del cuento de microservicios | `06-cloud-microservicios/` | ❌ (pendiente) |
| 8 | **Mensajería**: Kafka y RabbitMQ con Spring (`@KafkaListener`, errores, DLQ) | Ya hay POC de Kafka | `06-cloud-microservicios/` | ✅ `messaging-streaming/` |
| 9 | **Validación avanzada** (`@Constraint` propios, grupos) | Va más allá de `@Valid` | `02-web-rest/` | ❌ |
| 3b | **Diseño de entidades y code smells**: Value Objects con `record` + `@Embeddable`, data clumps, primitive obsession (hecho en teoría; falta el ejemplo de JPA con antes/después) | `03-data/` | ✅ `clean-code/code-smells-data-clumps.md` |
| 10 | **Virtual threads, imágenes y native** (Dockerfile, capas, GraalVM) | "Cómo lo despliegas" y alternativa a reactivo | `06-cloud-microservicios/` | ❌ |

## 9. Kotlin: una pista paralela
**Idea:** las anotaciones y las librerías de Spring son las mismas; cambia la sintaxis. No se duplica todo en Kotlin: se hacen **ejemplos comparados** donde Kotlin aporta algo.

| Dónde | Qué se muestra en Kotlin | Qué cambia frente a Java |
|---|---|---|
| `02-web-rest` | El mismo controlador y DTO | `data class` en vez de `record`; seguridad ante nulos en el tipo |
| `03-data` | Entidad JPA | Plugins `kotlin-spring` y `kotlin-jpa` (clases abiertas, constructor sin argumentos); trampa de `data class` en entidades |
| `05-webflux` | **Corrutinas** (`suspend`, `Flow`) en vez de `Mono`/`Flux` | Es el caso donde Kotlin gana más |
| `06-cloud` | Configuración con DSL (`beans {}`, router DSL) | Alternativa a las anotaciones |

Regla: **un ejemplo por tema, junto al de Java**, dentro de la misma carpeta (subcarpeta `kotlin/`); nunca una segunda carpeta por tema.

## 10. Spring AI: cómo madurarlo
Hoy hay un `demo` y un servidor MCP hexagonal (`mcp-sprind-ia`). Para madurar, en `07-ia/`:
| Paso | Contenido |
|---|---|
| 1 | `ChatClient`, plantillas de prompt y **salidas estructuradas** (a un `record`) |
| 2 | **Tool calling** con métodos Java (`@Tool`) |
| 3 | **RAG**: embeddings + base vectorial (pgvector) + `QuestionAnswerAdvisor` |
| 4 | **MCP**: cliente y servidor |
| 5 | **Memoria de chat** y *advisors* |
| 6 | **Observabilidad y evaluación** (trazas, costo de tokens) y *guardrails* |
Conecta con la teoría de [`../software-engineering/ai-engineering/`](../software-engineering/ai-engineering): allí el concepto, aquí el código en Spring.

## 11. Java 17 / 21 / 25 con Spring y Kotlin: el balanceo
**Línea base propuesta:** Spring Boot 4.x con **Java 21** (LTS ampliamente soportada); Java 25 (LTS más reciente) se prueba al final como verificación. Boot 4 exige Java 17 como mínimo. *Confirmar versiones exactas antes de fijarlas.*

| Característica | Desde | Dónde se aplica en el repo |
|---|---|---|
| `record` | 16 | DTOs, eventos, respuestas de IA estructuradas |
| Clases `sealed` y *pattern matching* con `switch` | 17 / 21 | Resultados de dominio (éxito, error), mapeo de errores |
| Bloques de texto | 15 | SQL, JSON y prompts de IA |
| *Record patterns* y colecciones secuenciadas | 21 | Utilidades; solo si aportan claridad |
| **Virtual threads** (`spring.threads.virtual.enabled=true`) | 21 | Alternativa a WebFlux en I/O bloqueante; **comparar los dos** con una prueba de carga en `05-webflux` |
| Null-safety del framework (JSpecify) | Framework 7 | Alinea Java con lo que Kotlin ya hace |

**Reglas de uso:**
1. **Una sola versión de Java por todo el repo** (se declara en un único lugar: `README` raíz y el toolchain de Gradle/Maven).
2. Se usa la característica nueva **solo si hace el código más simple**, no por moda. Cada una se documenta en `00-historia-y-evolucion.md` con "antes → ahora".
3. Kotlin y Java conviven en el mismo proyecto cuando el tema lo pide, con el mismo toolchain.

## 12. Orden de trabajo (reemplazado por la §15)
| Etapa | Contenido |
|---|---|
| **A · Limpiar** | Fases 0–2 de la §6: tag, inventario, borrados evidentes, `00-historia-y-evolucion.md` |
| **B · Reconstruir** | Fase 3 de la §6, con Java 21 y Boot 4.x, **con tests desde el principio** (huecos 1 y 2) |
| **C · Huecos** | AOP → Batch → Spring AI → Caching → Gateway/Config → validación → native/virtual threads |
| **D · Kotlin** | Los ejemplos de la §9, tema por tema, a medida que cada uno se reconstruye |
| **E · Cierre** | README raíz y resúmenes en `software-engineering` |

> **Regla de capacidad:** este repo es un frente aparte de los 2 del plan de carrera. Va **después del lab 04 de Kubernetes**, un tema por semana, y solo entra al plan cuando se abra un hueco.

---

## 13. Mapa completo de Spring (qué existe en spring.io y qué toca)
Prioridad **A** = se pide casi siempre; **B** = depende del área; **C** = nicho (explorar y listo).

| Proyecto | Para qué sirve | Prior. | ¿Hecho hoy? | Destino |
|---|---|---|---|---|
| **Framework (Core/DI, AOP, Test)** | Beans, inyección, proxies | A | Core viejo (XML); AOP ❌ | `01-core` |
| **Boot** | Auto-configuración, starters, Actuator | A | ✅ disperso | todo |
| **MVC** | Capa web REST | A | ✅ viejo | `02-web-rest` |
| **Data (JPA)** | Repositorios, transacciones | A | ❌ **sin POC propia** | `03-data` |
| **Security** | Autenticación, JWT, OAuth2, método | A | ✅ viejo, **repasar** | `04-security` |
| **Validation** | `@Valid`, constraints propios | A | básico | `02-web-rest` |
| **Config** (`@Value`, `@ConfigurationProperties`, perfiles; y **Config Server**) | Configuración externa | A | parcial; **repasar** | `01-core` / `06-cloud` |
| **Kafka** (Spring for Apache Kafka) | Productor/consumidor, errores, reintentos | A/B | POC `demoKafka` | `07-mensajeria-batch` |
| **AMQP** (RabbitMQ) | Colas con exchanges, DLQ | B | ❌ | `07-mensajeria-batch` |
| **Batch** | ETL, procesos masivos | B | ❌ (hay teoría) | `07-mensajeria-batch` |
| **Cloud** (Gateway, Config, CircuitBreaker, LoadBalancer) | Microservicios | B | solo Function | `06-cloud-microservicios` |
| **WebFlux / R2DBC** | Reactivo | B | ✅ viejo | `05-webflux` |
| **Data Redis / Cache** | Caché | B | ❌ | `03-data` |
| **Modulith** | Monolito modular con eventos y verificación de límites | B | ❌ | `08-modulith-arquitectura` |
| **AI** | LLM, RAG, MCP | B | parcial | `09-ia` |
| **Integration** | Patrones EIP (canales, transformadores) | C | ❌ | `10-explorar` |
| **Web Services** (SOAP) | Servicios SOAP/WSDL: **aparece en banca con sistemas legados** | C (alto para tu perfil) | ❌ | `10-explorar` |
| **Shell** | CLIs con Spring | C | ❌ | `10-explorar` |
| **Web Flow** | Flujos de páginas (apps antiguas con vistas) | C (legado) | ❌ | `10-explorar`, solo README |
| **GraphQL**, **Authorization Server**, **HATEOAS**, **REST Docs**, **Session**, **Vault**, **Statemachine** | Casos concretos | C | ❌ | `10-explorar`, bajo demanda |

> Anotaste "Create Hub" y no estoy seguro de a qué proyecto te refieres (¿**Spring GraphQL**? ¿**Spring Cloud**?). Confírmalo y lo ubico en la tabla.

## 14. Repaso de entrevista: lo que se pregunta siempre
Se convierte en una nota de repaso por tema dentro de cada carpeta. Esto es el **temario base**.

### 14.1 Beans e inyección: de XML a hoy
| Época | Cómo se declaraba un bean | Estado |
|---|---|---|
| Spring 1–2 | `<bean id="x" class="..."/>` en XML | Obsoleto (solo en legado) |
| Spring 2.5 | `@Component`/`@Service`/`@Repository` + `<context:component-scan>` | Vigente (sin el XML) |
| Spring 3 | `@Configuration` + `@Bean` (Java config) | Vigente |
| Boot | `@SpringBootApplication` = `@Configuration` + `@ComponentScan` + `@EnableAutoConfiguration` | Estándar |

| Inyección | Hoy |
|---|---|
| **Constructor** (recomendada) | Con **un solo constructor no hace falta `@Autowired`**; campos `final`, fácil de testear |
| Setter | Solo para dependencias opcionales |
| **Campo** (`@Autowired` en el atributo) | **Evitar**: no se puede hacer `final`, oculta dependencias, dificulta los tests |
| **Lombok** `@RequiredArgsConstructor` | Genera el constructor de los `final`; es comodidad, no obligación (con `record` o Kotlin ni se necesita) |

Preguntas típicas: ciclo de vida del bean (`@PostConstruct` y `@PreDestroy` ahora de `jakarta.annotation`), *scopes* (singleton, prototype, request), `@Primary` vs `@Qualifier`, dependencias circulares (y por qué es mal diseño), `@Value` vs **`@ConfigurationProperties`** (tipado, validable; con `record` y constructor), perfiles (`@Profile`), `@Conditional*` (cómo funciona la auto-configuración).

### 14.2 Spring Security: qué anotaciones y piezas saber
| Pieza | Qué es / qué se pregunta |
|---|---|
| `@EnableWebSecurity` + bean **`SecurityFilterChain`** | Reemplaza a `WebSecurityConfigurerAdapter` (eliminado en Security 6) |
| DSL con **lambdas** (`http.authorizeHttpRequests(a -> a...)`) | Forma actual de configurar; la encadenada con `.and()` quedó obsoleta |
| `authorizeHttpRequests` + `requestMatchers` | Reglas por ruta (antes `authorizeRequests`/`antMatchers`) |
| **`@EnableMethodSecurity`** | Reemplaza a `@EnableGlobalMethodSecurity` |
| `@PreAuthorize`, `@PostAuthorize`, `@Secured`, `@PreFilter`/`@PostFilter` | Seguridad por método con SpEL |
| `@AuthenticationPrincipal` | Obtener el usuario en el controlador |
| `PasswordEncoder` (BCrypt, `DelegatingPasswordEncoder`) | Nunca guardar contraseñas en claro |
| `UserDetailsService` / `AuthenticationManager` / `AuthenticationProvider` | Cómo se autentica |
| `OncePerRequestFilter` | Filtro propio (p. ej. JWT) y su posición en la cadena |
| **Resource Server** (`oauth2ResourceServer(jwt)`) | Validar JWT sin escribir el filtro a mano |
| CSRF y CORS | Cuándo se desactiva CSRF (API sin estado con token) y cómo se configura CORS |
| Tests: `@WithMockUser`, `@WithUserDetails`, `SecurityMockMvcRequestPostProcessors` | Probar autorización |
> Boot 4 trae Spring Security 7, que elimina más APIs obsoletas: **verificar contra la versión exacta** al escribir el proyecto.

### 14.3 Otros temas de repaso (uno por carpeta)
- **Data:** N+1 y soluciones, `@Transactional` (propagación, aislamiento, autoinvocación), `LAZY` vs `EAGER`, proyecciones, paginación (offset vs keyset), `@Embeddable` (ver [`code smells`](../software-engineering/clean-code/code-smells-data-clumps.md)).
- **Web:** `@RestController`, `@ControllerAdvice` + `ProblemDetail` (RFC 9457), validación, versionado de API, códigos HTTP.
- **Boot:** auto-configuración, starters, Actuator, perfiles, `@ConfigurationProperties`.
- **Testing:** slices (`@WebMvcTest`, `@DataJpaTest`), Testcontainers, `@MockitoBean` (reemplaza a `@MockBean` en versiones recientes; verificar).

## 15. Orden de ejecución actualizado (reemplaza a §12)
| Etapa | Contenido | Estado |
|---|---|---|
| **0** | Tag + inventario | ✅ hecha |
| **A · Limpiar** | Revisar el CSV contigo → borrar lo evidente (38) → `00-historia-y-evolucion.md` | ⏳ siguiente |
| **B · Reconstruir (A-prioritarios)** | `04-security` → `02-web-rest` → `01-core` (+AOP) → `03-data` (**POC nueva**) | ⏳ |
| **C · Tier B** | `07` Kafka/AMQP/Batch → `06` Gateway/Config/resiliencia → `05` WebFlux → `08` Modulith → `09` AI | ⏳ |
| **D · Kotlin y Java moderno** | Ejemplos comparados tema por tema (§9, §11) | ⏳ |
| **E · Explorar (Tier C)** | README por proyecto; código solo si se usa | ⏳ |
| **F · Cierre** | README raíz y resúmenes en `software-engineering` | ⏳ |

**Capacidad:** frente aparte de los 2 del plan de carrera; entra tras el lab 04 de Kubernetes, un tema por semana. Las etapas A y B dan el mayor retorno en entrevistas.
