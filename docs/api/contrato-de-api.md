# Contrato de API

Fecha de redacción: 14-12-2026

Autor: Herberth

Borrador del contrato entre la app Android y el backend, en [openapi.yaml](./openapi.yaml) (OpenAPI 3.1). Se armó con lo que piden las historias de Jira (TK-62 a TK-85) y los wireframes. Es **temporal**: sirve para avanzar los tickets del backend y los repositorios falsos de la app, y se cierra en TK-26. Cualquier cambio de contrato se hace primero en este archivo y después en el código.

## Contenido

- [Reglas generales](#reglas-generales)
- [Errores](#errores)
- [Endpoints por historia](#endpoints-por-historia)
- [Decisiones confirmadas](#decisiones-confirmadas)
- [Decisiones propuestas por confirmar](#decisiones-propuestas-por-confirmar)
- [Orden sugerido para el backend](#orden-sugerido-para-el-backend)

## Reglas generales

- **Entrada única:** la app solo habla con el Gateway, en `/api/v1`. El Gateway reparte por prefijo:

  | Prefijo | Servicio |
  | ------- | -------- |
  | `/health` | Gateway |
  | `/auth`, `/me` | Identity |
  | `/accounts`, `/categories`, `/movements`, `/summary` | Finance |

- **Puerto local:** el Gateway escucha en `8080`. La app en debug usa `http://localhost:8080/`; con el celular por USB, `adb reverse tcp:8080 tcp:8080` lleva ese `localhost` a la PC.
- **Sesión:** todo pide `Authorization: Bearer <JWT>`, salvo `/health` y `/auth/*`. El JWT lo emite Identity con los claims `sub`, `tenant_id`, `email` y `name`, y cada servicio lo valida por sí mismo.
- **Tenant:** sale siempre del token. Nunca viaja en la ruta, la consulta ni una cabecera. Un recurso de otro tenant responde `404`, igual que uno inexistente (TK-67).
- **Dinero:** enteros en centavos (`int64`), con nombres que terminan en `Cents`, como dice [Arquitectura](../arquitectura/arquitectura.md#dinero). El tope por monto es Bs 99.999.999,99 (`9999999999`).
- **Fechas:** un movimiento tiene un día (`YYYY-MM-DD`), sin hora. Las marcas de registro (`createdAt`) van en UTC. "Hoy" y "el mes en curso" se calculan con la hora de Bolivia (UTC−4).
- **Nombres JSON:** en camelCase, como los serializa ASP.NET por defecto. Los identificadores son UUID.

## Errores

Todas las respuestas de error usan ProblemDetails (RFC 9457) con un campo `code` estable. La app traduce el `code` a un mensaje propio; nunca muestra `title` ni `detail`.

| Código HTTP | `code` | Cuándo |
| ----------- | ------ | ------ |
| 400 | `validation_error` | Datos inválidos; `errors` trae los mensajes por campo |
| 401 | `unauthorized` | Falta el token, no es válido o venció |
| 401 | `invalid_credentials` | Correo o contraseña incorrectos |
| 401 | `invalid_google_token` | Google no validó el token |
| 404 | `not_found` | No existe o es de otro tenant |
| 409 | `duplicate_name` | Cuenta o categoría con un nombre ya usado |
| 409 | `email_taken` | El correo ya está registrado |
| 409 | `category_in_use` | La categoría tiene movimientos; trae `movementCount` |
| 502, 503 o 504 | `service_unavailable` | El Gateway responde, pero Identity o Finance no; se puede reintentar |
| Otros 5xx | `internal_error` | Error inesperado del backend |
| Otros 4xx | `request_error` | Petición que el backend no acepta y que no tiene un código propio |

Los tres últimos pueden salir en cualquier endpoint, así que `openapi.yaml` no los repite en cada uno. Si la app recibe un `code` que no conoce, muestra un mensaje de error genérico.

## Endpoints por historia

| Historia | Endpoint |
| -------- | -------- |
| TK-62 Iniciar sesión | `POST /auth/login` |
| TK-63 Iniciar sesión con Google | `POST /auth/google` |
| TK-64 Cerrar sesión | Ninguno: la app borra el token |
| TK-65 Registrarme (sin sprint) | `POST /auth/register` |
| TK-85 Ver mi perfil | `GET /me` |
| TK-68 Ver mis cuentas | `GET /accounts` |
| TK-69 Crear una cuenta | `POST /accounts` |
| TK-70 Editar una cuenta | `GET /accounts/{id}` y `PUT /accounts/{id}` |
| TK-71 Archivar una cuenta | `POST /accounts/{id}/archive` |
| TK-72 Ver mis categorías | `GET /categories` |
| TK-73 Crear una categoría | `POST /categories` |
| TK-74 Editar una categoría | `PUT /categories/{id}` |
| TK-75 Eliminar una categoría | `DELETE /categories/{id}` |
| TK-76 y TK-77 Registrar gasto o ingreso | `POST /movements` |
| TK-78 Ver mis movimientos | `GET /movements?from=&to=` |
| TK-79 Actualizar el saldo | Dentro de crear, editar y eliminar movimientos |
| TK-80 Editar un movimiento | `GET /movements/{id}` y `PUT /movements/{id}` |
| TK-81 Eliminar un movimiento | `DELETE /movements/{id}` |
| TK-82 Ver mi saldo total | `GET /summary/balance` |
| TK-83 Ver mis últimos movimientos | `GET /movements?limit=5` |
| TK-84 Ver el resumen del mes | `GET /summary/month?month=` |

`GET /summary/month` también alimenta el pastel del inicio (`byCategory`) y el resumen de Movimientos, con el filtro por cuenta y la comparación con el mes anterior.

## Decisiones confirmadas

**Tipos de cuenta (15-12-2026).** Son los del [wireframe de Cuentas](../producto/wireframes/cuentas.md). La app envía y recibe el código en `kind`, y muestra su propio texto:

| `kind` | Tipo |
| ------ | ---- |
| `cash` | Efectivo |
| `card` | Tarjeta |
| `digital_wallet` | Billetera digital |
| `person` | Persona |

Un código distinto responde `400` con `validation_error`.

**Cuentas fuera del saldo total (15-12-2026).** Cada cuenta lleva `includeInTotal`, que la persona cambia cuando quiere, por ejemplo para que alguien que le debe no aparezca en su saldo:

- Con `false`, la cuenta no suma ni resta en `GET /summary/balance`. Se sigue listando con su propio saldo.
- Vale para cualquier tipo de cuenta. Al crear es opcional y por defecto es `true`; al editar es obligatorio, para que un olvido no lo cambie.

**Cuentas de personas (15-12-2026).** Aceptan movimientos como cualquier otra cuenta: un gasto baja su saldo y un ingreso lo sube.

## Decisiones propuestas por confirmar

El contrato toma una postura en cada punto para poder avanzar. Si alguna no se acepta, se cambia aquí primero.

1. **Movimientos por día o por mes:** TK-78 pide un día a la vez y el wireframe trabaja por mes. `GET /movements` acepta cualquier rango, así que sirve para los dos; falta alinear la historia.
2. **Saldo guardado o calculado (TK-79):** el backend no lo guarda: lo calcula con el saldo inicial y los movimientos, así no queda desfasado al editar o eliminar uno. A la app no le cambia nada, `balanceCents` siempre llega calculado.
3. **Token sin renovación:** un solo JWT, con `expiresIn` en la respuesta. Propuesta: 7 días. Al vencer, la app vuelve a iniciar sesión. No hay token de renovación ni cierre de sesión en el servidor.
4. **Registro con nombre:** `POST /auth/register` pide nombre, como el wireframe de acceso, aunque TK-65 solo pide correo y contraseña.
5. **Ícono de categoría:** cada categoría guarda un `icon` del conjunto de Tabler. Es un agregado del diseño que TK-73 no pide.
6. **Conteo en categorías:** `monthMovementCount` cuenta los movimientos del mes en curso, como pide el wireframe de Categorías.
7. **Movimientos de cuentas archivadas:** no aparecen en las listas ni en los resúmenes, salvo que se pida esa cuenta con `accountId`. TK-83 lo pide para el inicio; para el resto es propuesta.
8. **Resumen del mes:** `includeInTotal` solo cambia el saldo total. Los ingresos y gastos del mes cuentan los movimientos de todas las cuentas activas, también los de personas y los de cuentas fuera del saldo total.
9. **Fuera del contrato:** GitHub (TK-66, sin sprint), recuperar contraseña, traslados entre cuentas y movimientos recurrentes.

## Orden sugerido para el backend

Cada paso desbloquea a la app, que mientras tanto usa repositorios falsos con estos mismos esquemas:

1. TK-25: esqueleto del Gateway, Identity y Finance, con `GET /health` en el puerto `8080`.
2. TK-30 y TK-33: `ITenantContext`, filtro global y sesión obligatoria en el Gateway.
3. TK-62 y TK-85: `POST /auth/login` y `GET /me`, con los usuarios de demostración de TK-31.
4. TK-34 y TK-35: categorías y cuentas semilla de cada tenant.
5. TK-68 a TK-71: cuentas.
6. TK-72 a TK-75: categorías.
7. TK-76 a TK-81: movimientos y saldos.
8. TK-82 a TK-84: resúmenes del inicio.
9. TK-63: Google, cuando esté listo el proveedor de TK-28.
