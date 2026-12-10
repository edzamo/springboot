# 01 · Core: contenedor, inyección y AOP

**Foco de repaso (prioridad A).** Lo que cualquier entrevista de Spring pregunta primero.

## Proyectos
| Proyecto | Qué hace | Estado |
|---|---|---|
| [`core-ioc-di/`](core-ioc-di/) | DI, scopes, ciclo de vida, `@Configuration`/`@Bean`, `@ConfigurationProperties`, `@Conditional`, AOP y proxies. **15 pruebas** | ✅ |

Referencia: [`resumenSpringCore5.pdf`](resumenSpringCore5.pdf) (resumen de curso, conservado).

## Lo que se pregunta siempre
| Pregunta | Respuesta corta |
|---|---|
| ¿Qué es IoC/DI? | El contenedor crea y entrega las dependencias; el código solo declara qué necesita |
| ¿Por qué inyección por constructor? | Dependencias `final`, obligatorias, objeto siempre válido, fácil de probar |
| ¿`@Primary` o `@Qualifier`? | `@Primary` = valor por defecto; `@Qualifier` = elección explícita |
| ¿Singleton frente a prototype? | Una instancia compartida frente a una nueva por petición; ojo con prototype dentro de singleton |
| ¿Cómo funciona `@Transactional`? | Un **proxy** (AOP) abre y cierra la transacción; por eso la autollamada la salta |
| ¿Qué hace `@SpringBootApplication`? | `@Configuration` + `@ComponentScan` + `@EnableAutoConfiguration` |

## Pendiente
Eventos, `BeanPostProcessor`, dependencias circulares, perfiles. Del curso antiguo (32 pasos, XML) quedó solo la historia en [`../00-historia-y-evolucion.md`](../00-historia-y-evolucion.md).
