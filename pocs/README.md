# POCs

**Regla:** una POC se queda aquí solo si es **algo fuerte e independiente** (varios servicios, caso de negocio, arquitectura propia). Si no, **baja al estudio de su tema** (por ejemplo, la POC de Kafka vive en [`../07-mensajeria-batch/`](../07-mensajeria-batch)).

| POC | Qué es | Estado |
|---|---|---|
| [`back-end-cuenta-bancaria/`](back-end-cuenta-bancaria/) | Back end REST de cuentas bancarias con Docker Compose (~40 clases) | 🟡 Boot viejo: migrar o documentar. **Revisar privacidad** (su README enlaza al repositorio de un banco) |
| [`PocEcommerce/`](PocEcommerce/) | Comercio electrónico con seguridad (~42 clases), venía del curso de Security | 🟡 Sin README: escribir qué hace y decidir si se migra |

## Retiradas el 10-dic-2026 (siguen en el tag `pre-reestructura`)
| POC | Dónde quedó cubierto |
|---|---|
| `Oauth2AutenticationServer` | Usaba *Spring Security OAuth* (descontinuado): ver [`../00-historia-y-evolucion.md`](../00-historia-y-evolucion.md#3-spring-security) |
| `billing-security` | [`../04-security`](../04-security) y [`../03-data`](../03-data) |
| `conference-demo` | [`../05-webflux`](../05-webflux) |
| `patient-data` | [`../02-web-rest`](../02-web-rest) y [`../03-data`](../03-data) |
