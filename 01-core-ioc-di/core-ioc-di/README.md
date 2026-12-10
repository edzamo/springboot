# core-ioc-di — el contenedor de Spring, explicado con pruebas

**Qué es:** un proyecto sin web, hecho solo de **pruebas que enseñan** cómo funciona el contenedor de Spring: inyección de dependencias, scopes, ciclo de vida, configuración y AOP. Reemplaza a los 32 pasos del curso de Spring Core (XML, setter, constructor, `@Autowired`…), fundidos en un solo temario.

| | |
|---|---|
| **Versiones** | Spring Boot 4.2.0 · Java 21 · Gradle (wrapper) |
| **Corre con** | `./gradlew test` (**15 pruebas ✅**) |
| **Tema** | [`../README.md`](../README.md) |

## 🍎 Con la frutería
Spring es el **encargado de la tienda**: tú escribes *qué* necesita cada empleado (el cajero necesita una balanza) y el encargado **se la entrega ya armada** (inyección de dependencias). Decide también si hay **una sola balanza para todos** (singleton) o **una nueva por cliente** (prototype), cuándo **abre** y **cierra** cada puesto (ciclo de vida) y puede colocar un **vigilante invisible** alrededor de un empleado para medir o auditar sin que él lo sepa (AOP).

## Mapa de lecciones
| Lección | Archivo y prueba | Idea |
|---|---|---|
| Inyección por constructor, `@Primary`, `@Qualifier`, lista de implementaciones | `di/` · `DiTests` | Dependencias `final`, obligatorias; con varias implementaciones se elige por `@Primary` o nombre |
| Scopes: singleton y prototype | `scope/` · `ScopeAndLifecycleTests` | Por defecto una sola instancia; un prototype dentro de un singleton se obtiene con `ObjectProvider` |
| Ciclo de vida | `lifecycle/` · `ScopeAndLifecycleTests` | constructor → `@PostConstruct` → uso → `@PreDestroy` (de `jakarta.annotation`) |
| Java config y `@Bean` | `config/AppConfig` | Para clases que no son tuyas (reemplaza al XML) |
| Configuración tipada | `config/ShopProperties` · `ConfigTests` | `@ConfigurationProperties` + `record` en vez de muchos `@Value` |
| Beans condicionales | `config/AppConfig` · `ConfigTests` | `@ConditionalOnProperty`: así funciona la auto-configuración de Boot |
| **AOP** | `aop/` · `AopTests` | Aspecto con `@Around`; el bean es un **proxy**; y la trampa de la autoinvocación |

## 1 · El ejemplo más simple: Clientes (empieza por aquí)
Dos preguntas distintas, dos dibujos. Paquete: `clientes/`.

**Pregunta 1 · ¿Quién crea a quién?** (pasa **una vez, al arrancar**). Se **inyectan colaboradores**, no datos.
```mermaid
graph LR
    subgraph SIN["Sin DI: el servicio se arma solo"]
        S1["ClienteService"] -- "new InMemoryClienteRepository()" --> R1["InMemoryClienteRepository"]
    end
    subgraph CON["Con DI: el contenedor lo arma"]
        CT["Contenedor de Spring"] -- "1 crea" --> R2["InMemoryClienteRepository<br/>@Repository"]
        CT -- "2 crea y le pasa el repositorio<br/>por el constructor" --> S2["ClienteService<br/>@Service"]
        S2 -. "depende de la interfaz" .-> I["ClienteRepository"]
        R2 -. "implementa" .-> I
    end
```
Sin DI el servicio queda **pegado** a una implementación (no puedes cambiarla ni probar sin ella). Con DI solo conoce la interfaz: cambias a JPA y el servicio no se entera.

**Pregunta 2 · ¿Por dónde viaja el dato?** (pasa **en cada petición**). Aquí aparece el DTO: **no se inyecta**, se crea con `new` y circula.
```mermaid
sequenceDiagram
    participant C as Cliente (llamador)
    participant S as ClienteService (bean)
    participant R as ClienteRepository (bean)
    C->>S: registrar(ClienteDto)
    S->>S: dto.aEntidad() → Cliente
    S->>R: save(Cliente)
    R-->>S: Cliente
    S->>S: ClienteDto.desde(cliente)
    S-->>C: ClienteDto
    Note over C,R: Beans (viven siempre): ClienteService, ClienteRepository.<br/>Datos (viven una petición): ClienteDto, Cliente.
```
| | Bean (lo gestiona Spring) | Dato (lo creas tú) |
|---|---|---|
| Ejemplos | `ClienteService`, `InMemoryClienteRepository` | `ClienteDto`, `Cliente` |
| Cuántos hay | 1 (singleton) | uno por petición |
| Cómo se obtiene | Constructor (inyección) | `new` / `record` |

Código: `clientes/ClienteService` · `clientes/ClienteRepository` · `clientes/InMemoryClienteRepository` · `clientes/ClienteDto` · `clientes/Cliente` · prueba `ClienteTests` (con contenedor y **sin** contenedor: la ventaja de DI).

## 2 · Cómo está armado (clases e interfaces clave)
```mermaid
classDiagram
    direction LR
    class Notifier {
        <<interface>>
        +send(String) String
    }
    class EmailNotifier {
        <<Component, Primary>>
    }
    class SmsNotifier {
        <<Component sms>>
    }
    class PushNotifier {
        <<Component>>
    }
    class NotificationService {
        <<Service>>
        -Notifier primary
        -Notifier sms
        -List~Notifier~ all
        +viaPrimary(String) String
        +viaSms(String) String
        +broadcast(String) List~String~
    }
    Notifier <|.. EmailNotifier
    Notifier <|.. SmsNotifier
    Notifier <|.. PushNotifier
    NotificationService --> Notifier : constructor, @Qualifier, List

    class TicketMachine {
        <<Service>>
        +next() Ticket
    }
    class Ticket {
        <<Component prototype>>
    }
    TicketMachine ..> Ticket : ObjectProvider

    class PriceService {
        <<Service>>
        +withTax(BigDecimal) BigDecimal
        +outer(BigDecimal) BigDecimal
        +inner(BigDecimal) BigDecimal
    }
    class Timed {
        <<annotation>>
    }
    class TimingAspect {
        <<Aspect>>
        +time(ProceedingJoinPoint) Object
    }
    class AspectLog {
        <<Component>>
        +add(Call)
        +methods() List~String~
    }
    class Call {
        <<record>>
        String method
        Duration elapsed
    }
    PriceService ..> Timed : marca los métodos
    TimingAspect ..> Timed : "@Around(@annotation)"
    TimingAspect --> AspectLog : inyecta
    AspectLog *-- Call
    class ShopProperties {
        <<ConfigurationProperties>>
        String name
        int maxItems
    }
    class AppConfig {
        <<Configuration>>
    }
    AppConfig ..> ShopProperties : @EnableConfigurationProperties
```

## 3 · ¿Qué pasa en una llamada? (AOP y proxies)
**El contenedor ya envolvió `PriceService` en un proxy al arrancar. Una llamada normal y la trampa de la autollamada:**
```mermaid
sequenceDiagram
    participant C as Cliente (prueba)
    participant P as Proxy de PriceService
    participant A as TimingAspect
    participant S as PriceService real
    C->>P: withTax(100)
    P->>A: time(pjp)
    A->>S: pjp.proceed()
    S-->>A: 115.00
    A->>A: log.add(Call("withTax", elapsed))
    A-->>C: 115.00
    C->>P: outer(100)
    P->>S: outer(100) sin aspecto (no tiene @Timed)
    S->>S: this.inner(100)
    Note over S: this es el objeto real, no el proxy:<br/>@Timed de inner() NO se ejecuta.<br/>Misma trampa de @Transactional, @Cacheable y @PreAuthorize.
```

## 4 · Del diagrama al código
Rutas relativas a `src/main/java/com/ezamora/core/`.
| Caja del diagrama | Clase real | Qué demuestra |
|---|---|---|
| `@SpringBootApplication` | `CoreApplication` | Punto de arranque; activa el escaneo |
| `ClienteService`, `ClienteRepository`, `ClienteDto` | `clientes/ClienteService`, `clientes/ClienteRepository`, `clientes/InMemoryClienteRepository`, `clientes/ClienteDto`, `clientes/Cliente` | Ejemplo base: quién crea a quién y por dónde viaja el DTO |
| `NotificationService`, `Notifier` y sus 3 implementaciones | `di/NotificationService`, `di/Notifier`, `di/EmailNotifier`, `di/SmsNotifier`, `di/PushNotifier` | Constructor, `@Primary`, `@Qualifier`, `List<T>` |
| `TicketMachine` / `Ticket` | `scope/TicketMachine`, `scope/Ticket` | prototype dentro de singleton con `ObjectProvider` |
| `Connection` / `LifecycleLog` | `lifecycle/Connection`, `lifecycle/LifecycleLog`, `lifecycle/LifecycleConfig` | constructor → `@PostConstruct` → `@PreDestroy` |
| `AppConfig` / `ShopProperties` / `AuditTrail` | `config/AppConfig`, `config/ShopProperties`, `config/AuditTrail` | `@Bean`, `@ConfigurationProperties` con `record`, `@ConditionalOnProperty` |
| `PriceService` (proxy y real) | `aop/PriceService` | Proxy CGLIB y autoinvocación |
| `TimingAspect` / `Timed` / `AspectLog` | `aop/TimingAspect`, `aop/Timed`, `aop/AspectLog` | `@Around` sobre una anotación propia |
| Pruebas | `src/test/java/com/ezamora/core/` `DiTests`, `ScopeAndLifecycleTests`, `AopTests`, `ConfigTests` | Una por lección |

## 5 · Antes → ahora
| Antes (Java 8/11, Spring 4/5) | Ahora (Java 21, Spring 7) | Por qué |
|---|---|---|
| `@Autowired` sobre campos, también en las pruebas | Constructor; en las pruebas, `spring.test.constructor.autowire.mode=all` ([`junit-platform.properties`](src/test/resources/junit-platform.properties)) | Dependencias `final` y obligatorias; sin reflexión sobre campos |
| Clase con getters, `equals` y `hashCode` a mano (o Lombok) | `record` (`ShopProperties`, `AspectLog.Call`) con validación en el constructor compacto | Inmutable, una línea, y la configuración inválida **falla al arrancar** |
| Bucles `for` para recorrer implementaciones | `all.stream().map(...).toList()` (`broadcast`) | Declarativo; `Stream.toList()` devuelve lista inmutable (Java 16) |
| `list.get(list.size() - 1)` | `list.getLast()` (colecciones secuenciadas, Java 21) | Intención clara, sin errores de índice |
| `javax.annotation.PostConstruct` | `jakarta.annotation.PostConstruct` | Java EE pasó a Jakarta EE (Spring 6+ exige `jakarta`) |

**Lo que no se forzó:** `sealed` + `switch` con patrones no aporta aquí (los `Notifier` son beans abiertos a extender); los virtual threads no aplican (no hay web ni E/S). Ver [`../../05-webflux/`](../../05-webflux/) para esa comparación.

## Conceptos que practica (repaso de entrevista)
IoC y DI · constructor frente a setter y campo (por qué se evita el campo) · `@Primary` frente a `@Qualifier` · `List<T>`/`ObjectProvider` · scopes y la trampa del prototype en un singleton · ciclo de vida · `@Configuration`/`@Bean` · `@ConfigurationProperties` frente a `@Value` · `@Conditional*` · proxies (JDK y CGLIB) y AOP · autoinvocación · dinero con `BigDecimal`.

## Lo que ya no se usa (el XML, etc.)
`<bean>` en XML, `ClassPathXmlApplicationContext`, inyección por campo… están en [`../../00-historia-y-evolucion.md`](../../00-historia-y-evolucion.md#1-beans-del-xml-a-las-anotaciones).

## Pendiente
Eventos (`ApplicationEventPublisher`) · `BeanPostProcessor` · `@Lazy` · dependencias circulares · perfiles (`@Profile`) · AOP con `@Before`/`@AfterThrowing`.
