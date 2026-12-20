# Backend

Fecha de redacción: 14-12-2026

Autor: Herberth

Cómo correr el backend de Tuki en local, con qué usuarios probarlo y qué se puede configurar. La arquitectura y las reglas entre capas están en [Arquitectura](../docs/arquitectura/arquitectura.md) y en [las reglas del backend](./AGENTS.md).

## Contenido

- [Requisitos](#requisitos)
- [Arrancar en local](#arrancar-en-local)
- [Usuarios de demostración](#usuarios-de-demostración)
- [Probar el inicio de sesión](#probar-el-inicio-de-sesión)
- [Probar las cuentas](#probar-las-cuentas)
- [Probar las categorías](#probar-las-categorías)
- [Probar los movimientos](#probar-los-movimientos)
- [Probar el resumen del mes](#probar-el-resumen-del-mes)
- [Configuración](#configuración)
- [Tests](#tests)
- [Antes de subir un cambio](#antes-de-subir-un-cambio)
- [Migraciones](#migraciones)

## Requisitos

- SDK de .NET 10.
- Docker, para PostgreSQL y para los tests de integración.

## Arrancar en local

Todos los comandos se corren desde la carpeta `backend/`.

1. Crear el archivo de secretos locales a partir del ejemplo y completar sus valores. Los valores reales del equipo se piden por un canal seguro; el `.env` nunca se sube al repositorio:

   ```bash
   cp .env.example .env
   ```

2. Levantar PostgreSQL. Escucha en el puerto `5433`, para no chocar con un PostgreSQL instalado en el equipo:

   ```bash
   docker compose up -d --wait
   ```

3. Arrancar cada servicio en su propia terminal:

   ```bash
   dotnet run --project src/Tuki.Gateway
   ```

   ```bash
   dotnet run --project src/Tuki.Identity
   ```

   ```bash
   dotnet run --project src/Tuki.Finance
   ```

4. Comprobar que responde:

   ```bash
   curl localhost:8080/api/v1/health
   ```

| Servicio | Puerto | Qué atiende |
| -------- | ------ | ----------- |
| Gateway | 8080 | Entrada única de la app: `/api/v1/...` |
| Identity | 5101 | `/api/v1/auth`, `/api/v1/me` |
| Finance | 5102 | `/api/v1/accounts`, `/categories`, `/movements`, `/summary` |

La app solo habla con el Gateway. Con el celular por USB, `adb reverse tcp:8080 tcp:8080` lleva el `localhost:8080` del celular a la PC.

Identity y Finance aplican sus migraciones al arrancar y, en desarrollo, Identity carga los usuarios de demostración. Para detener PostgreSQL sin borrar sus datos, usar `docker compose stop`; para borrarlos, `docker compose down -v`.

## Usuarios de demostración

Dos tenants con un usuario cada uno, para probar el inicio de sesión y que ningún tenant ve los datos del otro. La contraseña de los dos es `Demo1234`.

| Correo | Nombre | Tenant |
| ------ | ------ | ------ |
| `ana@tuki.test` | Ana Rojas | Hogar Rojas |
| `bruno@tuki.test` | Bruno Vargas | Hogar Vargas |

Son datos de prueba: se cargan solo si `DemoData__Enabled` es `true`, que es el valor de desarrollo.

## Probar el inicio de sesión

```bash
curl -X POST localhost:8080/api/v1/auth/login -H "Content-Type: application/json" -d '{"email":"ana@tuki.test","password":"Demo1234"}'
```

La respuesta trae `accessToken`. Con él se pide el perfil:

```bash
curl localhost:8080/api/v1/me -H "Authorization: Bearer <accessToken>"
```

Sin token, el Gateway responde `401` con `code: unauthorized`. Con una contraseña incorrecta, Identity responde `401` con `code: invalid_credentials`.

## Probar el registro y Google

El registro crea el usuario y su tenant, y deja la sesión iniciada (`201`). Un correo repetido responde `409` con `code: email_taken`:

```bash
curl -X POST localhost:8080/api/v1/auth/register -H "Content-Type: application/json" -d '{"name":"Carla Soto","email":"carla@tuki.test","password":"clave1234"}'
```

`POST /api/v1/auth/google` recibe `{"idToken": "..."}`, el ID token que entrega Google a la app. Se valida contra `Google__ClientId` (en `.env`): sin él, o con un token que Google no acepta, responde `401` con `code: invalid_google_token`. La primera vez crea el usuario y su tenant; si el correo ya existe, entra a esa cuenta. Solo se acepta un correo que Google haya verificado.

## Configurar el acceso con Google y GitHub

Sin esta configuración el registro y el login con correo funcionan, pero `POST /auth/google` y `POST /auth/github` rechazan todo con `401`. Los valores van en `backend/.env` (que no se sube); nunca en `appsettings` ni en el chat.

### Google (TK-28)

1. Entra a [Google Cloud Console](https://console.cloud.google.com/) y crea un proyecto llamado `Tuki`.
2. Ve a **APIs y servicios → Pantalla de consentimiento de OAuth**. Elige **Externo**, completa el nombre de la app y tu correo, y en **Usuarios de prueba** agrega los correos con los que se va a probar (mientras la app esté en modo prueba, solo ellos pueden entrar).
3. Ve a **Credenciales → Crear credenciales → ID de cliente de OAuth → Aplicación web**. Ponle el nombre `Tuki backend`; no necesita orígenes ni URI de redirección. Copia el **ID de cliente** (termina en `.apps.googleusercontent.com`).
4. Crea otro ID de cliente, tipo **Android**, con el paquete `bo.tuki.app` y la huella SHA-1 del keystore de depuración de quien prueba la app (`keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android`). Este no se usa en el backend, pero sin él Google no deja entrar desde la app.
5. En `backend/.env` pon `Google__ClientId=<el ID de cliente de tipo Web>`.
6. La app (Credential Manager) debe pedir el token con ese mismo ID de tipo Web como `serverClientId`; si usa otro, el backend lo rechaza porque no fue emitido para él.

El ID de cliente no es un secreto, así que se puede compartir por chat.

### GitHub (TK-66)

1. Entra a [GitHub → Settings → Developer settings → OAuth Apps](https://github.com/settings/developers) y crea una **New OAuth App**.
2. Nombre `Tuki`, **Homepage URL** la del repositorio y **Authorization callback URL** `tuki://oauth/github` (la dirección a la que GitHub devuelve a la app; la app debe registrar ese esquema).
3. Crea la app y copia el **Client ID**. Luego pulsa **Generate a new client secret** y cópialo en ese momento: GitHub no lo vuelve a mostrar.
4. En `backend/.env` pon `GitHub__ClientId=<Client ID>` y `GitHub__ClientSecret=<Client secret>`.
5. La app abre en el navegador `https://github.com/login/oauth/authorize?client_id=<Client ID>&scope=user:email&redirect_uri=tuki://oauth/github`, recibe el `code` en esa dirección y lo envía a `POST /auth/github` con el cuerpo `{"code": "...", "redirectUri": "tuki://oauth/github"}`.

El Client secret **sí es un secreto**: ponlo tú mismo en el `.env`, no lo pegues en chats ni en tickets. Para el despliegue, va como variable de entorno del servicio Identity.

Se prueban con `curl`, usando un `idToken` o un `code` reales:

```bash
curl -X POST localhost:8080/api/v1/auth/google -H "Content-Type: application/json" -d '{"idToken":"<idToken de Google>"}'
curl -X POST localhost:8080/api/v1/auth/github -H "Content-Type: application/json" -d '{"code":"<code de GitHub>"}'
```

## Desplegar en Render (TK-58)

El [render.yaml](../render.yaml) de la raíz describe todo en el plan gratuito: la base `tuki-db` y tres servicios web en Docker (`tuki-gateway`, `tuki-identity` y `tuki-finance`), cada uno con su `Dockerfile.<servicio>` en esta carpeta. El despliegue lo hace Render al detectar cambios en `master`; no hay un workflow propio.

Pasos, una sola vez:

1. En el [panel de Render](https://dashboard.render.com/), **New → Blueprint**, conecta el repositorio y elige `master`. Render crea la base y los tres servicios.
2. En `tuki-identity → Environment`, pega el valor de `GitHub__ClientSecret` (el que se generó en la OAuth App de GitHub). Es lo único que Render te pide a mano.
3. Revisa las direcciones públicas de los servicios en el panel. Si Render los llamó distinto a `tuki-identity` y `tuki-finance` (porque el nombre ya existía), corrige en `tuki-gateway → Environment` las variables `ReverseProxy__Clusters__identity__Destinations__default__Address` y `...finance...` con las direcciones reales.
4. Prueba: `curl https://tuki-gateway.onrender.com/api/v1/health`. La dirección del Gateway es la que la app debe usar como base (`.../api/v1`).

Cosas que conviene saber:

- La clave del JWT (`Jwt__SigningKey`) la genera Render una vez y la comparten los tres servicios. No uses la de desarrollo.
- Los datos de demostración no se cargan en Render (`DemoData__Enabled` no está activo): los usuarios se crean al registrarse o con Google y GitHub.
- Identity y Finance aplican sus migraciones al arrancar, cada una en su esquema de la misma base.
- Render entrega la conexión a la base como URL; el backend la convierte al formato de Npgsql solo.
- Los servicios gratuitos se duermen tras 15 minutos sin tráfico y la primera petición tarda cerca de un minuto en despertarlos. La base gratuita de Render vence a los 30 días: hay que renovarla o subirla de plan.
- Los Client ID de Google y GitHub no cambian con la URL del backend, así que no hay que tocar nada en sus consolas.

### Backend desplegado

Estado al 20-12-2026, versión `v0.1.0` desplegada desde `master`.

| Qué | Valor |
| --- | ----- |
| URL base para la app | `https://tuki-gateway.onrender.com/api/v1` |
| Prueba rápida | `curl https://tuki-gateway.onrender.com/api/v1/health` responde `{"status":"ok"}` |
| Servicios en Render | `tuki-gateway`, `tuki-identity` y `tuki-finance` (web, Docker, plan gratuito, región Oregon) |
| Base de datos | `tuki-db`, PostgreSQL 18 gratuito; Identity usa el esquema `identity` y Finance el `finance` |
| Cómo se creó | Blueprint `tuki-backend` desde `master` y `render.yaml`, con sincronización automática |
| Cómo se actualiza | Cada push a `master` redespliega solo. No hay nada que correr a mano |
| Cuenta de Render | La de Herberth. Quien necesite ver logs o variables debe pedir que lo inviten al workspace |

La app solo habla con el Gateway, que reparte a Identity y Finance por sus direcciones públicas de Render. Esos dos también son alcanzables desde internet, así que cada servicio valida el JWT por sí mismo y no confía en el Gateway.

**Qué está probado en la nube:** `GET /health`, registro con correo (`201`), `GET /me`, `GET /accounts` con las tres cuentas semilla, `401` sin sesión, y login con GitHub con una cuenta real. Con Google solo se probó que rechaza tokens falsos con `invalid_google_token`, porque un token válido solo sale de la app Android.

**Variables de cada servicio** (se editan en el panel de Render, en `Environment`; nunca en el repositorio):

| Servicio | Variables |
| -------- | --------- |
| Todos | `Jwt__SigningKey`, del grupo `tuki-shared` (la genera Render y es la misma para los tres) |
| `tuki-gateway` | `ReverseProxy__Clusters__identity__...__Address` y `...finance...`, con las direcciones públicas de los otros dos servicios |
| `tuki-identity` | `ConnectionStrings__Identity` (la entrega Render), `Google__ClientId`, `GitHub__ClientId` y `GitHub__ClientSecret` (el secreto, puesto a mano en el panel) |
| `tuki-finance` | `ConnectionStrings__Finance` (la entrega Render) |

**Cómo apunta la app:** `tuki.apiUrl.release` en `gradle.properties` tiene la URL base de arriba, así que la versión release habla con la nube. La versión debug sigue apuntando al backend local (`http://localhost:8080/api/v1/`, con `adb reverse`). Para probar la app debug contra la nube, sin tocar el archivo versionado, se pasa `-Ptuki.apiUrl.debug=https://tuki-gateway.onrender.com/api/v1/` a Gradle.

**Datos que hay en la nube:** no se cargan los usuarios de demostración. Existen dos usuarios de prueba creados al verificar el despliegue: la cuenta de GitHub de Herberth y `prueba-nube@tuki.test`. No son datos reales de uso.

**Google en modo prueba:** mientras la pantalla de consentimiento esté en estado Prueba, solo pueden entrar con Google los correos agregados como usuarios de prueba en la consola de Google Cloud (proyecto `Tuki`, sección Público).

**Qué falta:**

- La app Android todavía no implementa los flujos de Google (Credential Manager, con el Client ID de tipo Web como `serverClientId`) ni de GitHub (navegador y esquema `tuki://oauth/github`).
- Si cambia el nombre de un servicio en Render, hay que corregir las direcciones del Gateway.
- La base gratuita vence a los 30 días de crearse (hacia el 19-01-2027): hay que subirla de plan antes de esa fecha o se pierden los datos.

Para probar una imagen en local, desde `backend/`:

```bash
docker build -f Dockerfile.gateway -t tuki-gateway .
```

## Probar las cuentas

Con el mismo token se listan las cuentas. La primera vez que un tenant entra, Finance le crea tres en cero: Efectivo, Tarjeta y Billetera digital.

```bash
curl localhost:8080/api/v1/accounts -H "Authorization: Bearer <accessToken>"
```

Para crear una, el saldo inicial va en centavos (Bs 150,50 es `15050`) y `kind` es `cash`, `card`, `digital_wallet` o `person`:

```bash
curl -X POST localhost:8080/api/v1/accounts -H "Authorization: Bearer <accessToken>" -H "Content-Type: application/json" -d '{"name":"Ahorros","kind":"cash","initialBalanceCents":15050}'
```

Si ya hay una cuenta activa con ese nombre, sin distinguir mayúsculas, responde `409` con `code: duplicate_name`.

Con el `id` de una cuenta, en lugar de `<id>`, se puede ver, editar y archivar:

```bash
curl localhost:8080/api/v1/accounts/<id> -H "Authorization: Bearer <accessToken>"
```

```bash
curl -X PUT localhost:8080/api/v1/accounts/<id> -H "Authorization: Bearer <accessToken>" -H "Content-Type: application/json" -d '{"name":"Viaje","kind":"card","includeInTotal":false}'
```

```bash
curl -X POST localhost:8080/api/v1/accounts/<id>/archive -H "Authorization: Bearer <accessToken>"
```

Editar cambia el nombre, el tipo y si la cuenta suma al saldo total (`includeInTotal`), nunca el saldo inicial. Archivar responde `204` sin cuerpo: la cuenta deja de salir en la lista, pero se conserva. Una cuenta que no existe o es de otro tenant responde `404` con `code: not_found`.

El saldo total suma las cuentas activas con `includeInTotal` en `true`, que es el valor por defecto al crear:

```bash
curl localhost:8080/api/v1/summary/balance -H "Authorization: Bearer <accessToken>"
```

## Probar las categorías

Cada tenant empieza con 12 categorías. `type` filtra por gasto (`expense`) o ingreso (`income`); sin él, vienen todas:

```bash
curl "localhost:8080/api/v1/categories?type=income" -H "Authorization: Bearer <accessToken>"
```

| Tipo | Categorías semilla |
| ---- | ------------------ |
| Gasto | Comida, Transporte, Servicios, Ocio, Casa, Salud, Compras y Otros |
| Ingreso | Sueldo, Recreo, Regalos y Otros |

Para crear una, `icon` es el nombre de un ícono de Tabler:

```bash
curl -X POST localhost:8080/api/v1/categories -H "Authorization: Bearer <accessToken>" -H "Content-Type: application/json" -d '{"name":"Freelance","type":"income","icon":"briefcase"}'
```

Con el `id` de una categoría se edita y se elimina. Editar cambia el nombre y el ícono, nunca el tipo:

```bash
curl -X PUT localhost:8080/api/v1/categories/<id> -H "Authorization: Bearer <accessToken>" -H "Content-Type: application/json" -d '{"name":"Trabajos","icon":"device-laptop"}'
```

```bash
curl -X DELETE localhost:8080/api/v1/categories/<id> -H "Authorization: Bearer <accessToken>"
```

Un nombre repetido dentro del mismo tipo responde `409` con `code: duplicate_name`. `monthMovementCount` dice cuántos movimientos tiene en el mes en curso. Una categoría con movimientos, de cualquier fecha, no se elimina: responde `409` con `code: category_in_use` y cuántos tiene en `movementCount`.

## Probar los movimientos

Un movimiento necesita el `id` de una cuenta activa y el de una categoría de su mismo tipo. El monto va en centavos y la fecha es un día, sin hora:

```bash
curl -X POST localhost:8080/api/v1/movements -H "Authorization: Bearer <accessToken>" -H "Content-Type: application/json" -d '{"type":"expense","amountCents":2550,"date":"2026-12-15","note":"Almuerzo","accountId":"<id de la cuenta>","categoryId":"<id de la categoría>"}'
```

Un gasto baja el saldo de la cuenta y un ingreso lo sube. Con un monto negativo el efecto se invierte: sirve para un reembolso o una devolución. El monto no puede ser `0` ni la fecha futura, contando los días con la hora de Bolivia.

La lista va del más reciente al más antiguo. Todos los filtros son opcionales y se combinan: `from`, `to`, `accountId`, `type` y `limit`:

```bash
curl "localhost:8080/api/v1/movements?from=2026-12-01&to=2026-12-31&type=expense" -H "Authorization: Bearer <accessToken>"
```

Los movimientos de una cuenta archivada solo vienen si se pide esa cuenta con `accountId`.

Con el `id` de un movimiento se puede ver, editar y eliminar:

```bash
curl localhost:8080/api/v1/movements/<id> -H "Authorization: Bearer <accessToken>"
```

```bash
curl -X PUT localhost:8080/api/v1/movements/<id> -H "Authorization: Bearer <accessToken>" -H "Content-Type: application/json" -d '{"amountCents":3000,"date":"2026-12-15","note":"Almuerzo","accountId":"<id de la cuenta>","categoryId":"<id de la categoría>"}'
```

```bash
curl -X DELETE localhost:8080/api/v1/movements/<id> -H "Authorization: Bearer <accessToken>"
```

Editar pide todos los datos con las mismas reglas que al registrar, también que la cuenta esté activa, y nunca cambia el tipo. Eliminar responde `204` sin cuerpo. En los dos casos los saldos quedan al día. Un movimiento que no existe o es de otro tenant responde `404` con `code: not_found`.

## Probar el resumen del mes

Trae los ingresos, los gastos y la diferencia del mes, los totales del mes anterior para compararlos y la suma de cada categoría para el gráfico del inicio:

```bash
curl "localhost:8080/api/v1/summary/month?month=2026-12" -H "Authorization: Bearer <accessToken>"
```

Con `accountId` cuenta solo los movimientos de esa cuenta. Sin él entran todas las cuentas activas, también las que tienen `includeInTotal` en `false`: ese atributo solo cambia el saldo total.

## Configuración

Los secretos van en `backend/.env`, que leen `docker compose` y los servicios .NET en desarrollo. [.env.example](./.env.example) lista todas las variables con valores de ejemplo. Cada valor también se puede pasar como variable de entorno, que gana sobre el `.env`; en .NET se usa `__` en lugar de `:`.

| Variable | Servicio | Para qué |
| -------- | -------- | -------- |
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | docker compose | Base, usuario y contraseña del PostgreSQL local. |
| `Jwt__SigningKey` | Todos | Clave con la que Identity firma el JWT y los demás lo validan. Mínimo 32 bytes y la misma en los tres. |
| `Jwt__LifetimeDays` | Identity | Días de validez del token. Por defecto, 7. |
| `Gateway__RequireSession` | Gateway | Exige sesión en las rutas que no son `/health` ni `/auth`. Por defecto, `true`. |
| `ConnectionStrings__Identity` | Identity | Conexión a PostgreSQL. |
| `ConnectionStrings__Finance` | Finance | Conexión a PostgreSQL. En local es la misma base que Identity, con otro esquema. |
| `DemoData__Enabled` | Identity | Carga los usuarios de demostración. |

Sin clave JWT, el servicio no arranca y avisa que falta el `.env`. La clave de ejemplo empieza por `solo-desarrollo`: fuera de desarrollo el servicio no arranca con una clave así, y en producción el `.env` no se lee, así que los valores van como variables de entorno del servicio. El Gateway tampoco arranca fuera de desarrollo con `Gateway__RequireSession=false`.

## Tests

```bash
dotnet test
```

Los tests de Identity y Finance levantan un PostgreSQL real con Testcontainers, así que Docker tiene que estar en marcha. No usan la base de `docker compose` ni el `.env`: traen su propia configuración.

## Antes de subir un cambio

El CI ([ci.yml](../.github/workflows/ci.yml)) revisa el formato, el build y los tests en cada PR a `develop` que cambie el backend. Para encontrar los fallos antes, desde la raíz del repositorio y con Docker en marcha:

```bash
./gradlew verificarBackend
```

Corre los mismos comandos que el CI. Si falla el formato, se corrige desde la carpeta `backend/`. La primera vez, antes hay que restaurar las herramientas con `dotnet tool restore`:

```bash
dotnet csharpier format .
```

El formato lo da [CSharpier](https://csharpier.com), no `dotnet format`: los dos no coinciden en todo. El CI solo lo revisa, con `dotnet csharpier check .`. Las migraciones quedan fuera, porque las genera `dotnet-ef`. Los avisos del compilador cuentan como errores.

En un PR a `master` el CI no repite los tests, porque ya pasaron en los PR a `develop`.

## Migraciones

Cada servicio guarda sus tablas en su propio esquema de PostgreSQL (`identity` y `finance`). La herramienta `dotnet-ef` está fijada en `dotnet-tools.json`; la primera vez hay que restaurarla:

```bash
dotnet tool restore
```

Para crear una migración de Identity después de cambiar sus entidades:

```bash
dotnet ef migrations add NombreDelCambio --project src/Tuki.Identity --output-dir Data/Migrations --namespace Tuki.Identity.Infrastructure.Migrations
```

Para Finance, el mismo comando cambiando `Tuki.Identity` por `Tuki.Finance` en los dos lugares. El espacio de nombres terminado en `Infrastructure.Migrations` mantiene las migraciones en la capa `Infrastructure`.

En la primera migración de un servicio, la herramienta deja el archivo `ModelSnapshot` en una carpeta `Tuki/` dentro del proyecto: hay que moverlo a `Data/Migrations/`.
