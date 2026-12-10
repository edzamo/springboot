# Historia y evolución de Spring: antes → ahora

Lo que se usaba y ya no, frente a lo que se usa hoy. Sirve para **leer código heredado** y para responder "¿cómo era antes?" en una entrevista. Reemplaza al código de los cursos antiguos (que sigue en el historial de git: tag `pre-reestructura`).

> Versiones: lo escrito aquí viene de mi conocimiento hasta mediados de 2026; **verifica contra tu versión exacta** antes de copiar código. Estado del repo: [`ESTADO.md`](ESTADO.md).

## Línea de tiempo (resumen)
| Etapa | Qué cambió |
|---|---|
| **Spring 1–2 (2004–2008)** | Beans declarados en **XML**; mucha configuración |
| **Spring 2.5–3 (2007–2011)** | **Anotaciones** (`@Component`, `@Autowired`) y **Java config** (`@Configuration`, `@Bean`) |
| **Spring Boot 1 (2014)** | Auto-configuración, starters, servidor embebido: se acabó el XML y el despliegue de `.war` |
| **Boot 2 (2018)** | Base en Spring 5; WebFlux (reactivo); Micrometer; Java 8+ |
| **Boot 3 (2022)** | **Java 17 mínimo**; `javax.*` → **`jakarta.*`**; Spring Security 6; trazas con Micrometer Tracing |
| **Boot 4 (2025)** | Spring Framework 7; arranque modular; reintento y límite de concurrencia en el núcleo; Spring Security 7. *Verificar detalles.* |

## 1. Beans: del XML a las anotaciones
**Antes (XML):**
```xml
<bean id="repo" class="com.demo.PedidoRepository"/>
<bean id="servicio" class="com.demo.PedidoService">
    <property name="repo" ref="repo"/>
</bean>
```
**Hoy:**
```java
@Repository class PedidoRepository { }

@Service
class PedidoService {
    private final PedidoRepository repo;
    PedidoService(PedidoRepository repo) { this.repo = repo; }   // un constructor: sin @Autowired
}
```
| Antes | Ahora |
|---|---|
| `<bean>` en XML | `@Component`, `@Service`, `@Repository`, `@Controller` |
| `<context:component-scan>` | `@ComponentScan` (ya incluido en `@SpringBootApplication`) |
| XML de beans de terceros | `@Configuration` + métodos `@Bean` |
| `ClassPathXmlApplicationContext` | `SpringApplication.run(...)` |
| Inyección por **setter** o por **campo** (`@Autowired`) | Inyección por **constructor**; `final`; con Lombok `@RequiredArgsConstructor`, con `record`/Kotlin no hace falta nada |
| `@Value("${x}")` repartido | `@ConfigurationProperties` tipado y validable |
| `@PostConstruct`/`@PreDestroy` de `javax.annotation` | Los mismos, de **`jakarta.annotation`** |

El XML solo se encuentra hoy en **sistemas heredados**: sirve para leerlo, no para escribirlo.

## 2. `javax` → `jakarta` (Boot 3)
Java EE pasó a Eclipse Foundation (Jakarta EE) y los paquetes cambiaron de nombre: `javax.persistence` → `jakarta.persistence`, `javax.servlet` → `jakarta.servlet`, `javax.validation` → `jakarta.validation`. **Es un cambio mecánico** que se automatiza con OpenRewrite; pero rompe cualquier librería que aún use `javax`.

## 3. Spring Security
**Antes (≤ Boot 2.6, Security 5):**
```java
@Configuration @EnableWebSecurity
class Seguridad extends WebSecurityConfigurerAdapter {
    @Override protected void configure(HttpSecurity http) throws Exception {
        http.authorizeRequests().antMatchers("/admin/**").hasRole("ADMIN")
            .anyRequest().authenticated().and().httpBasic();
    }
}
```
**Hoy (Security 6+):**
```java
@Configuration @EnableWebSecurity @EnableMethodSecurity
class Seguridad {
    @Bean SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        return http
            .authorizeHttpRequests(a -> a.requestMatchers("/admin/**").hasRole("ADMIN")
                                         .anyRequest().authenticated())
            .httpBasic(Customizer.withDefaults())
            .build();
    }
}
```
| Antes | Ahora |
|---|---|
| Heredar de `WebSecurityConfigurerAdapter` | Declarar un bean `SecurityFilterChain` |
| `authorizeRequests()`, `antMatchers()` | `authorizeHttpRequests()`, `requestMatchers()` |
| Encadenar con `.and()` | **Lambdas** (`Customizer`) |
| `@EnableGlobalMethodSecurity` | `@EnableMethodSecurity` |
| Escribir el filtro JWT a mano | `oauth2ResourceServer(o -> o.jwt(...))` |
| Servidor de autorización propio con Spring Security OAuth (descontinuado) | **Spring Authorization Server**, o un proveedor externo (Keycloak, Auth0, Entra ID) |

## 4. MVC: de "todo en el controlador" a capas
| Antes | Ahora |
|---|---|
| Controladores que devuelven **vistas** (JSP/Thymeleaf), lógica en el controlador | Controlador **delgado** (REST/JSON) → servicio → repositorio |
| Entidad JPA expuesta directamente | **DTO** (`record`) en el borde |
| Manejo de errores disperso | `@RestControllerAdvice` + **`ProblemDetail`** (RFC 9457) |
| Una arquitectura única en capas | Capas **o hexagonal** (ver [`../software-engineering/software-architectures/`](../software-engineering/software-architectures)) |
Spring MVC **sigue vigente**; lo que cambió es cómo se organiza alrededor.

**Vistas en el servidor (clásico):** formularios con `@ModelAttribute`, `Model`/`ModelAndView`, JSP o Thymeleaf, sesiones de servidor (`HttpSession`) y `ViewResolver` eran el estándar; hoy el servidor suele ofrecer solo API JSON y el frontend (Angular, React) es aparte. Thymeleaf sigue vivo para páginas de servidor y correos, pero ya no es el caso por defecto.

## 5. Resiliencia y microservicios
| Antes | Ahora |
|---|---|
| **Hystrix** (Netflix, en mantenimiento desde 2018) | **Resilience4j** (vía Spring Cloud CircuitBreaker) |
| **Ribbon** + **Eureka** | Spring Cloud **LoadBalancer**; en Kubernetes, el propio *Service* |
| **Zuul** | **Spring Cloud Gateway** |
| **Feign** (OpenFeign) | **HTTP Interface** (`@HttpExchange`) / `RestClient`; Feign aún se usa |
| `RestTemplate` | **`RestClient`** (síncrono) y `WebClient` (reactivo) |
| **Spring Retry** (librería aparte) | Reintento en el **núcleo** (Framework 7) |
| **Sleuth** (trazas) | **Micrometer Tracing** (Boot 3+) |
Detalle en [`../software-engineering/frameworks/spring-boot/resiliencia-y-operacion.md`](../software-engineering/frameworks/spring-boot/resiliencia-y-operacion.md).

## 6. Java y concurrencia
| Antes | Ahora |
|---|---|
| POJOs con getters/setters y Lombok `@Data` | `record` para DTOs y Value Objects |
| `if`/`instanceof` encadenados | `switch` con *pattern matching* y clases `sealed` |
| Hilos de plataforma + pool; o **reactivo** para escalar I/O | **Virtual threads** (`spring.threads.virtual.enabled=true`), reactivo solo si lo necesitas de verdad |
| Cadenas con `+` y `\n` | Bloques de texto |

## 7. Pruebas
| Antes | Ahora |
|---|---|
| JUnit 4 (`@RunWith`) | **JUnit 5** (`@ExtendWith`); `@SpringBootTest` y *slices* (`@WebMvcTest`, `@DataJpaTest`) |
| H2 "para simular" la BD | **Testcontainers** con la BD real |
| `@MockBean` | `@MockitoBean` en versiones recientes *(verificar)* |

## 8. Persistencia
| Antes | Ahora |
|---|---|
| Hibernate con XML (`.hbm.xml`) y `EntityManager` a mano | Spring Data JPA (repositorios por convención) |
| `Date`/`Calendar` | `java.time` (`Instant`, `LocalDate`) |
| Dialectos configurados a mano | Detección automática (Hibernate 6) |
| Acceso JDBC con `JdbcTemplate` | Sigue vigente; además `JdbcClient` (Spring 6.1) |

## Cuándo te toca una migración (guía rápida)
1. Subir **primero a la última 2.7**, luego a 3.x, y recién después a 4.x: no saltes versiones mayores.
2. Aplicar las **recetas de OpenRewrite** (`javax` → `jakarta`, propiedades renombradas).
3. Revisar las **dependencias de terceros** que aún usen `javax`.
4. Cambiar la seguridad a `SecurityFilterChain`.
5. Correr la suite de pruebas después de cada salto.
