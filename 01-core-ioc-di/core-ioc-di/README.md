# core-ioc-di — el contenedor de Spring, explicado con pruebas

**Qué es:** un proyecto sin web, hecho solo de **pruebas que enseñan** cómo funciona el contenedor de Spring: inyección de dependencias, scopes, ciclo de vida, configuración y AOP. Reemplaza a los 32 pasos del curso de Spring Core (XML, setter, constructor, `@Autowired`…), fundidos en un solo temario.

| | |
|---|---|
| **Versiones** | Spring Boot 4.2.0 · Java 21 · Gradle (wrapper) |
| **Corre con** | `./gradlew test` (**11 pruebas ✅**) |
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

## Cómo se ve el contenedor
```mermaid
graph TD
    APP["@SpringBootApplication<br/>escanea y configura"] --> CTX["ApplicationContext<br/>(el contenedor)"]
    CTX --> B1["NotificationService"]
    CTX --> B2["EmailNotifier @Primary"]
    CTX --> B3["SmsNotifier 'sms'"]
    CTX --> B4["PushNotifier"]
    B1 -. "constructor" .-> B2
    B1 -. "@Qualifier('sms')" .-> B3
    B1 -. "List&lt;Notifier&gt;" .-> B4
    CTX --> P["PriceService (PROXY)"]
    P --> A["TimingAspect @Around"]
    A --> R["PriceService real"]
```

### Por qué el aspecto no corre en una autollamada
```mermaid
sequenceDiagram
    participant C as Cliente
    participant P as Proxy (lo inyectado)
    participant A as Aspecto
    participant S as PriceService real
    C->>P: withTax()
    P->>A: intercepta
    A->>S: proceed()
    S-->>C: resultado
    Note over C,S: outer() → this.inner() NO pasa por el proxy: el aspecto no corre.<br/>Es la misma trampa de @Transactional, @Cacheable y @PreAuthorize.
```

## Conceptos que practica (repaso de entrevista)
IoC y DI · constructor frente a setter y campo (por qué se evita el campo) · `@Primary` frente a `@Qualifier` · `List<T>`/`ObjectProvider` · scopes y la trampa del prototype en un singleton · ciclo de vida · `@Configuration`/`@Bean` · `@ConfigurationProperties` frente a `@Value` · `@Conditional*` · proxies (JDK y CGLIB) y AOP · autoinvocación · dinero con `BigDecimal`.

## Lo que ya no se usa (el XML, etc.)
`<bean>` en XML, `ClassPathXmlApplicationContext`, inyección por campo… están en [`../../00-historia-y-evolucion.md`](../../00-historia-y-evolucion.md#1-beans-del-xml-a-las-anotaciones).

## Pendiente
Eventos (`ApplicationEventPublisher`) · `BeanPostProcessor` · `@Lazy` · dependencias circulares · perfiles (`@Profile`) · AOP con `@Before`/`@AfterThrowing`.
