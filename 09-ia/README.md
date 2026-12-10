# 09 · Spring AI y MCP

**Prioridad B.** Integrar modelos de lenguaje en aplicaciones Spring.

## Proyectos
| Proyecto | Qué hace | Estado |
|---|---|---|
| [`demo/`](demo/) | WebFlux + generación de imágenes y canciones con Spring AI (OpenAI) | 🟡 Boot 4.1 / Spring AI 2.0: alinear a 4.2 y añadir README y pruebas |
| [`mcp-sprind-ia/`](mcp-sprind-ia/) | Servidor MCP con arquitectura hexagonal | 🟡 Boot 3.3: migrar y revisar su README |

## Ruta para madurarlo (de `PLAN-REESTRUCTURA.md` §10)
`ChatClient` y salidas estructuradas a `record` → **tool calling** (`@Tool`) → **RAG** con pgvector → **MCP** cliente y servidor → memoria de chat y *advisors* → observabilidad, costo de tokens y *guardrails*.

Teoría: [`../../software-engineering/ai-engineering/`](../../software-engineering/ai-engineering).
