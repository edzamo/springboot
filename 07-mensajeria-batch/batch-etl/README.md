# batch-etl — Spring Batch: leer, procesar, escribir en bloques

**Qué es:** un trabajo por lotes (ETL) que importa un CSV de productos, **limpia y valida** cada fila y la guarda en la base de datos. Muestra lo que Batch hace mejor: **chunks transaccionales, saltar filas malas y filtrar otras**, con un repositorio de metadatos que permite reiniciar un job donde falló.

| | |
|---|---|
| **Versiones** | Spring Boot 4.2.0 · Spring Batch 6 · Java 21 · H2 · Gradle (wrapper) |
| **Corre con** | `./gradlew test` (**1 prueba ✅** que cubre el flujo completo) |
| **Tema** | [`../README.md`](../README.md) · teoría: [`spring-batch.md`](../../../software-engineering/frameworks/spring-boot/spring-batch.md) |

## 🍎 Con la frutería
Llega el **camión con 5 cajas** anotadas en una lista. Un empleado las revisa **de dos en dos** (chunk): lee la etiqueta (reader), la **normaliza o la rechaza** (processor) y la coloca en el almacén (writer). Si una etiqueta dice "precio: abc", la **saltan y siguen** (skip); si dice precio negativo, la **apartan sin registrarla** (filter). Y si se va la luz, al volver retoman **desde el último bloque confirmado**, no desde cero.

## Flujo
```mermaid
graph LR
    CSV["products.csv<br/>5 filas"] --> R["FlatFileItemReader<br/>→ RawProduct"]
    R --> P{"ItemProcessor"}
    P -->|"válida"| W["JdbcBatchItemWriter<br/>→ product_clean"]
    P -->|"null = filtrada<br/>(precio negativo)"| X1["descartada, contada"]
    P -->|"excepción<br/>(precio 'abc')"| X2["saltada (skip),<br/>máx. 2"]
    W --> DB[("H2")]
    M[("Metadatos del job<br/>BATCH_* tablas")] -.-> R
```
Cada **chunk de 2** es una transacción: lo confirmado no se pierde si falla el siguiente.

## Qué demuestra la prueba
`importsGoodRows_skipsBadOnes_filtersNegatives` — con 5 filas: **leídas 5 · saltadas 1 (`abc`) · filtradas 1 (`-1.00`) · escritas 3** y nombres normalizados a mayúsculas (`BANANO`, `MANZANA`, `PERA`).

## Archivos clave
| Archivo | Para qué |
|---|---|
| `ProductJobConfig.java` | Reader, processor, writer, `Step` con chunk y tolerancia a fallos, y el `Job` |
| `products.csv` | Datos de entrada (con una fila mala y una negativa a propósito) |
| `schema.sql` | Tabla de destino |
| `ProductJobTests.java` | `@SpringBatchTest` + `JobLauncherTestUtils` |

## Conceptos que practica (repaso de entrevista)
Job → Step → chunk (reader/processor/writer) · tamaño de chunk = frecuencia de commit · **skip** (excepción tolerada) frente a **filter** (`null` en el processor) · `skipLimit` · repositorio de metadatos (`JobRepository`) · parámetros e identidad de un `JobInstance` · `spring.batch.job.enabled=false` (no lanzar al arrancar).

## Hallazgos de Batch 6 / Boot 4
Las clases se reorganizaron en paquetes nuevos (`...core.job.Job`, `...core.step.Step`, `...infrastructure.item.*`), el starter se llama `spring-boot-starter-batch-jdbc` y el paso con chunk recibe explícitamente el gestor de transacciones.

## Pendiente
Reintento (`retry`) y `retryLimit` · reinicio tras fallo (`restart`) · *partitioning* y pasos paralelos · lanzar con un scheduler ([Quartz](../../../software-engineering/messaging-streaming/quartz-scheduler.md) o `@Scheduled`) · *listeners* (`StepExecutionListener`) · leer de BD con paginación.
