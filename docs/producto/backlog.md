# Backlog del sprint 3

Fecha de redacción: 18-12-2026

Autor: Herberth

Backlog reestructurado de Tuki para el sprint 3. Agrupa por flujo del producto lo que antes eran tickets sueltos y ordena todo por prioridad. Las reglas para redactar cada ticket siguen en [Historias de usuario](./historias-de-usuario.md); este documento fija **qué** se hace y **en qué orden**. Jira debe quedar igual que este documento.

## Contenido

- [Qué cambió y por qué](#qué-cambió-y-por-qué)
- [El backend ya está hecho](#el-backend-ya-está-hecho)
- [Prioridades](#prioridades)
- [Épicas](#épicas)
- [Prioridad alta](#prioridad-alta)
- [Prioridad media](#prioridad-media)
- [Prioridad mínima](#prioridad-mínima)
- [Asignación del sprint 3](#asignación-del-sprint-3)
- [Tickets que se retiran](#tickets-que-se-retiran)
- [Equivalencia con los tickets anteriores](#equivalencia-con-los-tickets-anteriores)

## Qué cambió y por qué

Antes había 85 tickets, 24 de ellos historias partidas por acción ("Crear una cuenta", "Editar una cuenta", "Archivar una cuenta") y todos con prioridad Medium. Ahora cada flujo es **una sola historia** con sus acciones como criterios de aceptación y, si hace falta, como sub-tareas. Una historia solo se parte cuando sus piezas tienen prioridades distintas (por ejemplo, registrar movimientos es Alta y corregirlos es Media).

Las tareas siguen la misma idea: lo que antes eran varias tareas de un mismo tema ahora es una.

## El backend ya está hecho

Gateway, Identity y Finance están implementados y documentados. Por eso:

- **No hay tareas de backend** en este backlog.
- Cada historia de la app dice qué endpoints usa, y la fuente de verdad es el [Contrato de API](../api/contrato-de-api.md) y su [openapi.yaml](../api/openapi.yaml). Si la app necesita algo que el contrato no ofrece, se avisa a Herberth y no se cambia el backend dentro de la historia.
- Las reglas de dinero (centavos, nombres que terminan en `Cents`), tenant (sale del token) y errores (`code` de ProblemDetails) están en el contrato y valen para todas las historias. No se repiten en cada una.

## Prioridades

| Prioridad | Prioridad en Jira | Significado |
| --------- | ----------------- | ----------- |
| Alta | High | Tiene que funcionar en la demostración final |
| Media | Medium | Completa el producto, pero la demostración funciona sin ella |
| Mínima | Lowest | Queda registrado para más adelante; no se trabaja en este sprint |

El corte de la demostración es: iniciar sesión, gestionar cuentas, registrar y ver movimientos, e inicio con saldo.

Los puntos son una estimación propuesta con la escala de [Scrum en Tuki](../proceso/scrum.md). Se confirman en la planificación.

## Épicas

| Épica | Qué reúne |
| ----- | --------- |
| Acceso | Entrar, registrarse y salir |
| Cuentas | Gestión de cuentas |
| Categorías | Gestión de categorías |
| Movimientos | Registrar, ver y corregir movimientos |
| Inicio y ajustes | Pantalla de inicio y perfil |
| Repositorio y CI | Configuración de GitHub |
| Documentación | README y este backlog |
| Despliegue y entrega | Despliegue, prueba de punta a punta y demostración |

Se cierran las épicas Base técnica, Multitenencia y datos semilla, y Diseño visual, porque todo su trabajo está aprobado. La épica Equipo y herramientas de agentes se cierra porque sus tareas se retiran.

## Prioridad alta

Todas las historias de la app llevan además el criterio común "Cumple los criterios de UX del proyecto" de [Historias de usuario](./historias-de-usuario.md#criterios-comunes-del-frontend), que no cuenta en el límite de criterios.

### Acceder a la app

Épica: Acceso. Tipo: historia. Estimación: 8.

**Como** usuario

**quiero** registrarme, iniciar sesión (con correo o con Google) y cerrar sesión

**para** entrar a mis datos y proteger mi cuenta

Endpoints: `POST /auth/login`, `POST /auth/register`, `POST /auth/google`. Cerrar sesión no tiene endpoint: la app borra el token. Pantallas: [Acceso](./wireframes/acceso.md).

Criterios de aceptación:

- [ ] Con correo y contraseña correctos, la persona entra y la app guarda el token.
- [ ] Con credenciales incorrectas se muestra el mensaje que corresponde al error `invalid_credentials`.
- [ ] El registro pide nombre, correo y contraseña, y muestra el error de `email_taken` si el correo ya existe.
- [ ] Con Google, la app envía el token de Google y entra; si Google no lo valida, muestra el error de `invalid_google_token`.
- [ ] Cerrar sesión borra el token y vuelve a la pantalla de acceso.
- [ ] Si el token vence (`unauthorized`), la app vuelve a la pantalla de acceso.

Notas técnicas: el login con Google depende de que el proveedor de TK-28 esté configurado. Si no lo está al empezar, se hace primero lo demás y Google queda como sub-tarea.

Reemplaza a TK-62, TK-63, TK-64 y TK-65.

### Gestionar mis cuentas

Épica: Cuentas. Tipo: historia. Estimación: 8.

**Como** usuario

**quiero** ver, crear, editar y archivar mis cuentas

**para** reflejar dónde tengo mi dinero

Endpoints: `GET /accounts`, `POST /accounts`, `GET /accounts/{id}`, `PUT /accounts/{id}`, `POST /accounts/{id}/archive`. Pantallas: [Cuentas](./wireframes/cuentas.md) y [Nueva cuenta](./wireframes/nueva-cuenta.md).

Criterios de aceptación:

- [ ] La lista muestra cada cuenta con su nombre, su tipo y su saldo (`balanceCents`) en bolivianos.
- [ ] Al crear, la persona elige uno de los tipos del contrato (`cash`, `card`, `digital_wallet`, `person`) y la app muestra su texto en español.
- [ ] Cada cuenta tiene el interruptor "incluir en el saldo total" (`includeInTotal`), que por defecto es verdadero al crear y se envía siempre al editar.
- [ ] Un nombre repetido muestra el error de `duplicate_name` junto al campo.
- [ ] Archivar saca la cuenta de la lista sin pedir confirmación innecesaria.

Reemplaza a TK-68, TK-69, TK-70 y TK-71.

### Registrar y ver mis movimientos

Épica: Movimientos. Tipo: historia. Estimación: 8.

**Como** usuario

**quiero** registrar gastos e ingresos y ver mi lista de movimientos

**para** saber en qué se me va el dinero

Endpoints: `POST /movements`, `GET /movements?from=&to=` y `GET /summary/month?month=` para el resumen de la pantalla. Pantallas: [Movimiento nuevo](./wireframes/movimiento-nuevo.md) y [Movimientos](./wireframes/movimientos.md).

Criterios de aceptación:

- [ ] Registrar un gasto o un ingreso pide monto, cuenta y categoría, y la fecha de hoy viene puesta.
- [ ] El monto se envía en centavos y respeta el tope del contrato.
- [ ] La lista de movimientos se puede ver por mes y muestra cada movimiento con su monto, categoría y día.
- [ ] Después de registrar un movimiento, el saldo de su cuenta se ve actualizado (`balanceCents` llega calculado desde el backend).
- [ ] La pantalla muestra el resumen del mes con el filtro por cuenta.

Reemplaza a TK-76, TK-77, TK-78 y TK-79.

### Ver el inicio

Épica: Inicio y ajustes. Tipo: historia. Estimación: 5.

**Como** usuario

**quiero** ver mi saldo total, mis últimos movimientos y el resumen del mes al abrir la app

**para** saber cómo voy sin entrar a otras pantallas

Endpoints: `GET /summary/balance`, `GET /movements?limit=5` y `GET /summary/month?month=`. Pantalla: [Inicio](./wireframes/inicio.md).

Criterios de aceptación:

- [ ] El saldo total suma solo las cuentas que tienen `includeInTotal` en verdadero.
- [ ] Se ven los 5 últimos movimientos.
- [ ] El resumen del mes muestra ingresos, gastos y el pastel por categoría (`byCategory`).
- [ ] Con una cuenta nueva y sin movimientos, el inicio muestra el estado vacío y no una pantalla rota.

Reemplaza a TK-82, TK-83 y TK-84.

### Desplegar el sistema

Épica: Despliegue y entrega. Tipo: tarea. Estimación: 5.

## Objetivo

Publicar Gateway, Identity y Finance en Render con su Dockerfile y `render.yaml`, y comprobar que los servicios despiertan solos después de dormir.

## Criterios de aceptación

- [ ] Existen los Dockerfile y el `render.yaml`.
- [ ] El sistema desplegado responde `GET /health` en el Gateway.
- [ ] Tras un tiempo sin uso, el primer inicio de sesión funciona sin intervención manual.
- [ ] La URL del backend desplegado está documentada para que la app la use en su build de entrega.

Reemplaza a TK-58 y TK-59.

### Probar de punta a punta y preparar la demostración

Épica: Despliegue y entrega. Tipo: tarea. Estimación: 5.

## Objetivo

Recorrer con la app y el backend desplegado el flujo de la demostración y dejar listo el guion para presentarla.

## Criterios de aceptación

- [ ] El flujo completo funciona sin errores: iniciar sesión, crear una cuenta, registrar un gasto y ver el inicio con el saldo actualizado.
- [ ] Los fallos que aparezcan se registran como bug en Jira.
- [ ] Hay un guion de la demostración con el orden de pantallas y los datos de ejemplo.

Reemplaza a TK-60 y TK-61.

## Prioridad media

### Corregir movimientos

Épica: Movimientos. Tipo: historia. Estimación: 5.

**Como** usuario

**quiero** editar y eliminar un movimiento

**para** corregir un error sin que mi saldo quede mal

Endpoints: `GET /movements/{id}`, `PUT /movements/{id}`, `DELETE /movements/{id}`. Pantalla: [Movimiento](./wireframes/movimiento.md).

Criterios de aceptación:

- [ ] Se puede abrir un movimiento y cambiar su monto, cuenta, categoría o día.
- [ ] Al eliminar, el saldo de la cuenta se ve corregido al volver a la lista.
- [ ] Solo la eliminación pide confirmación.

Reemplaza a TK-80 y TK-81.

### Mis categorías

Épica: Categorías. Tipo: historia. Estimación: 8.

**Como** usuario

**quiero** ver, crear, editar y eliminar mis categorías

**para** clasificar mis movimientos a mi manera

Endpoints: `GET /categories`, `POST /categories`, `PUT /categories/{id}`, `DELETE /categories/{id}`. Pantalla: [Categorías](./wireframes/categorias.md).

Criterios de aceptación:

- [ ] La lista muestra cada categoría con su ícono y cuántos movimientos tuvo este mes (`monthMovementCount`).
- [ ] Al crear o editar se elige un ícono del conjunto Tabler que usa el contrato.
- [ ] Un nombre repetido muestra el error de `duplicate_name`.
- [ ] Eliminar una categoría con movimientos muestra el error de `category_in_use` con la cantidad de movimientos.

Reemplaza a TK-72, TK-73, TK-74 y TK-75.

### Ver mi perfil en ajustes

Épica: Inicio y ajustes. Tipo: historia. Estimación: 3.

**Como** usuario

**quiero** ver mi nombre y mi correo en ajustes

**para** confirmar con qué cuenta estoy usando la app

Endpoint: `GET /me`. Pantalla: [Más](./wireframes/mas.md).

Criterios de aceptación:

- [ ] Ajustes muestra el nombre y el correo de la persona que inició sesión.
- [ ] Desde la misma pantalla se puede cerrar sesión.

Reemplaza a TK-85.

### Dejar el repositorio listo para el equipo

Épica: Repositorio y CI. Tipo: tarea. Estimación: 2.

## Objetivo

Que cualquier integrante pueda abrir un PR sin pasos manuales pendientes en GitHub.

## Criterios de aceptación

- [ ] Existe la plantilla de pull request.
- [ ] Todas las personas del equipo tienen acceso al repositorio con el permiso que necesitan.

Reemplaza a TK-15.

### Completar el README con los comandos de arranque

Épica: Documentación. Tipo: tarea. Estimación: 2.

## Objetivo

Que alguien que clona el repositorio pueda levantar la app y el backend siguiendo el README.

## Criterios de aceptación

- [ ] El README explica cómo levantar el backend y cómo correr la app.
- [ ] Se siguió la skill `readme-portada`.

Es el mismo TK-48.

## Prioridad mínima

Se mantienen en Jira como muestra de lo contemplado para más adelante. No se trabajan en este sprint ni entran a su planificación.

| Ticket | Qué es | Por qué no entra ahora |
| ------ | ------ | ---------------------- |
| TK-66 | Historia: iniciar sesión con GitHub | El contrato de API no tiene endpoint para GitHub |
| TK-29 | Tarea: configurar el proveedor OAuth de GitHub | Es lo que necesita TK-66 |

## Asignación del sprint 3

Objetivo: **tener la base del APK funcional y desplegada en la nube.** El sprint dura solo el fin de semana, porque la materia pide más implementaciones para esa fecha y llegarán como tickets nuevos. Todo el equipo colabora; las historias de la app van al equipo de frontend y el despliegue, las pruebas y la documentación a Herberth.

| Persona | Tickets | Puntos |
| ------- | ------- | ------ |
| Alejandro Garzon | TK-62 Acceder a la app (alta), TK-85 Ver mi perfil en ajustes (media) | 11 |
| Jorge Gonzales | TK-68 Gestionar mis cuentas (alta) | 8 |
| Marcelo Llanos | TK-76 Registrar y ver mis movimientos (alta), TK-80 Corregir movimientos (media) | 13 |
| Ivar Tarifa | TK-82 Ver el inicio (alta), TK-72 Mis categorías (media) | 13 |
| Herberth | TK-58 Desplegar el sistema (alta), TK-60 Probar de punta a punta y preparar la demostración (alta), TK-48 README (media), TK-15 Repositorio listo para el equipo (media), TK-86 este backlog; TK-27 y TK-28 siguen en curso | 14 |

Dentro de cada persona se trabaja primero lo de prioridad alta y después lo de prioridad media. Acceder a la app va primero en el equipo porque el resto de las pantallas necesita la sesión iniciada.

## Tickets que se retiran

Dejan de ser parte del backlog porque ya no aportan a lo que se va a entregar.

| Grupo | Tickets | Motivo |
| ----- | ------- | ------ |
| Guías de MCP por herramienta | TK-53, TK-54, TK-55, TK-56, TK-57 | Ya no hacen falta |
| PR de práctica | TK-49, TK-50, TK-51, TK-52 | Eran un ejercicio de arranque |
| Automatización y herramientas de CI | TK-20, TK-21, TK-22, TK-23 | Costo mayor que su valor con el tiempo que queda |
| Diagramas y modelos | TK-39, TK-40, TK-41, TK-42, TK-43, TK-44, TK-45, TK-46, TK-47 | No son necesarios para la demostración |

## Equivalencia con los tickets anteriores

Los tickets aprobados y los que están en curso (TK-27 y TK-28) no cambian.

| Ticket nuevo | Reemplaza a |
| ------------ | ----------- |
| Acceder a la app | TK-62, TK-63, TK-64, TK-65 |
| Gestionar mis cuentas | TK-68, TK-69, TK-70, TK-71 |
| Registrar y ver mis movimientos | TK-76, TK-77, TK-78, TK-79 |
| Ver el inicio | TK-82, TK-83, TK-84 |
| Corregir movimientos | TK-80, TK-81 |
| Mis categorías | TK-72, TK-73, TK-74, TK-75 |
| Ver mi perfil en ajustes | TK-85 |
| Desplegar el sistema | TK-58, TK-59 |
| Probar de punta a punta y preparar la demostración | TK-60, TK-61 |
| Dejar el repositorio listo para el equipo | TK-15 |
| Completar el README con los comandos de arranque | TK-48 |

TK-67 (ver solo los datos de mi tenant) no tiene ticket propio en la app: el tenant sale del token y lo resuelve el backend, que ya tiene su prueba de aislamiento aprobada.
