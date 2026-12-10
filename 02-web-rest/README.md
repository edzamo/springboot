# 02 · Web y REST

**Foco de repaso (prioridad A).** La capa web de Spring MVC como se escribe hoy: APIs REST con JSON.

## Proyectos
| Proyecto | Qué hace | Estado |
|---|---|---|
| [`web-rest/`](web-rest/) | API completa: rutas, parámetros, validación, códigos HTTP, `ProblemDetail`, CORS, multipart, OpenAPI. **8 pruebas** | ✅ |

Referencia: [`resumenSpringBoot.pdf`](resumenSpringBoot.pdf) (resumen de curso, conservado).

## Lo que se pregunta siempre
| Pregunta | Respuesta corta |
|---|---|
| `@Controller` frente a `@RestController` | `@RestController` = `@Controller` + `@ResponseBody` (devuelve datos, no vistas) |
| `@PathVariable` frente a `@RequestParam` | Parte de la ruta (`/fruits/3`) frente a la query (`?minPrice=1`) |
| ¿Qué código devuelve un POST que crea? | **201** con cabecera `Location` |
| ¿Cómo manejas errores de forma global? | `@RestControllerAdvice` + `ProblemDetail` |
| ¿Para qué sirve CORS? | Permitir que el navegador llame a tu API desde otro origen |
| ¿Dónde va la lógica de negocio? | En el servicio; el controlador es delgado |

## Pendiente
Servicio + hexagonal, `RestClient`, validaciones propias, HATEOAS, pruebas de slice.
