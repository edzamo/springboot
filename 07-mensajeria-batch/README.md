# 07 · Mensajería y procesos por lotes

**Prioridad A/B.** Kafka, colas (AMQP/RabbitMQ) y Spring Batch. La teoría está en [`software-engineering`](../../software-engineering/messaging-streaming); aquí va el código.

## Proyectos
| Proyecto | Qué hace | Estado |
|---|---|---|
| [`kafka-demo/`](kafka-demo/) | Productor y consumidor con `spring-kafka` (venía de las POCs) | 🟡 **Boot 2.7**: migrar a Boot 4.2 y añadir README, reintentos y DLQ |
| `amqp-rabbit/` | Exchanges, colas, ack, DLQ con Spring AMQP | ⏳ por crear |
| [`batch-etl/`](batch-etl/) | Spring Batch: Job, Step, chunk, skip y filter, reintento. **1 prueba del flujo completo** | ✅ |

## Lo que se pregunta siempre
| Tema | Respuesta corta |
|---|---|
| Kafka frente a RabbitMQ | Log de eventos reproducible frente a cola de trabajo con ack ([`rabbitmq.md`](../../software-engineering/messaging-streaming/rabbitmq.md)) |
| Consumo idempotente | Entrega *al menos una vez*: el consumidor debe tolerar duplicados |
| Errores en consumidores | Reintento con espera → DLQ |
| Spring Batch | Job → Steps → Reader/Processor/Writer por *chunks*; reinicio desde donde falló |
