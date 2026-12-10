# web-rest — una API REST completa, de punta a punta

**Qué es:** el catálogo de frutas como **un solo proyecto** que recorre todo el temario web de Spring: rutas, parámetros, cuerpo y validación, códigos HTTP, errores estándar, CORS, subida de archivos y documentación OpenAPI. Funde los talleres antiguos (OpenWebinar, Workshop y la serie "documentation": ~84 proyectos paso a paso).

| | |
|---|---|
| **Versiones** | Spring Boot 4.2.0 · Java 21 · springdoc-openapi 3.2.1 · Gradle (wrapper) |
| **Corre con** | `./gradlew bootRun` (Swagger UI en `/swagger-ui.html`) · pruebas: `./gradlew test` (**8 pruebas ✅**) |
| **Tema** | [`../README.md`](../README.md) |

## 🍎 Con la frutería
La API es el **mostrador de la tienda**: el cliente (un navegador, una app) pide con un **formulario normalizado** (HTTP) y el mostrador responde siempre con un **código claro**: "aquí está" (200), "creado, y su ficha está aquí" (201), "no existe" (404), "tu pedido está mal rellenado" (400). Si el pedido está mal, el mostrador **explica qué campo falló** con el mismo formato siempre (`ProblemDetail`).

## Arquitectura
```mermaid
graph LR
    C["Cliente<br/>(navegador, app)"] -->|"HTTP + JSON"| F["Filtros / CORS"]
    F --> CT["FruitController<br/>@RestController (delgado)"]
    CT -->|"@Valid"| V["Validación<br/>(Bean Validation)"]
    CT --> R["FruitRepository<br/>(en memoria)"]
    CT -.->|"excepción"| H["ApiExceptionHandler<br/>@RestControllerAdvice"]
    H -->|"application/problem+json"| C
    D["springdoc"] -.->|"lee el controlador"| O["/v3/api-docs + Swagger UI"]
```

## Endpoints
| Método y ruta | Respuesta | Demuestra |
|---|---|---|
| `GET /api/v1/fruits?minPrice=&page=&size=` | 200 + lista | `@RequestParam` opcionales, filtro y paginación |
| `GET /api/v1/fruits/{id}` | 200 / **404** | `@PathVariable`, excepción → `ProblemDetail` |
| `POST /api/v1/fruits` | **201** + `Location` / **400** | `@Valid @RequestBody`, creación REST correcta |
| `PUT /api/v1/fruits/{id}` | 200 / 404 / 400 | Reemplazo |
| `DELETE /api/v1/fruits/{id}` | **204** / 404 | `@ResponseStatus` |
| `POST /api/v1/fruits/{id}/image` | 200 | Subida `multipart` y su límite (1 MB) |

## Qué hay en cada archivo
| Archivo | Para qué |
|---|---|
| `fruit/FruitController.java` | Controlador **delgado**: solo traduce HTTP ↔ aplicación |
| `fruit/Fruit.java` | DTO `record` con `@NotBlank`, `@Positive`, `@Schema` |
| `fruit/FruitRepository.java` | Almacén en memoria (la BD real está en [`03-data`](../../03-data)) |
| `error/ApiExceptionHandler.java` | **Un solo lugar** para errores → `ProblemDetail` (RFC 9457) |
| `config/WebConfig.java` | CORS global |
| `FruitApiTests.java` | Flujo CRUD, 400/404, parámetros, subida, CORS y OpenAPI |

## Conceptos que practica (repaso de entrevista)
`@RestController` · `@RequestMapping`/`@GetMapping`… · `@PathVariable`/`@RequestParam`/`@RequestBody` · **códigos HTTP** y `Location` · Bean Validation (`@Valid`) · **`@RestControllerAdvice` + `ProblemDetail`** · controlador delgado frente a lógica en el servicio · versionado por ruta · CORS · multipart · OpenAPI · pruebas con `MockMvc` · API con `record` como DTO.

## Lo que cambió (y por eso no está aquí)
Controladores que devuelven **vistas** (JSP, Thymeleaf), formularios, sesiones de servidor y Spring MVC "clásico" quedaron como historia: [`../../00-historia-y-evolucion.md`](../../00-historia-y-evolucion.md#4-mvc-de-todo-en-el-controlador-a-capas). El taller de curso (mercado de segunda mano con vistas, Boot 2) se retiró; sigue en el tag `pre-reestructura`.

## Pendiente
Capa de **servicio** y arquitectura hexagonal ([`../../../software-engineering/software-architectures/`](../../../software-engineering/software-architectures)) · cliente HTTP (`RestClient`) · validaciones propias (`@Constraint`, grupos) · `Specification`/filtros dinámicos · HATEOAS · ETag y caché HTTP · pruebas de *slice* (`@WebMvcTest`) · seguridad (ver [`04-security`](../../04-security)).
