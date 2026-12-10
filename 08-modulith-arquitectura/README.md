# 08 · Modulith y arquitectura

**Prioridad B.** Cómo organizar una aplicación para que **crezca sin enredarse**.

## Proyectos
| Proyecto | Qué hace | Estado |
|---|---|---|
| [`modulith-shop/`](modulith-shop/) | Tres módulos que se hablan por eventos, límites verificados, diagramas generados. **5 pruebas** | ✅ |

## Lo que se pregunta siempre
| Pregunta | Respuesta corta |
|---|---|
| ¿Monolito o microservicios? | Empieza con un monolito **modular**; separa cuando haya una razón (escala o equipos) |
| ¿Cómo evitas el "monolito espagueti"? | Módulos con API pública y reglas **verificadas** automáticamente |
| ¿Cómo se comunican los módulos? | Eventos, no llamadas directas |
| ¿Qué pasa si falla un listener? | El registro de eventos conserva el evento para reintentarlo |

Teoría de arquitectura: [`../../software-engineering/software-architectures/`](../../software-engineering/software-architectures).
