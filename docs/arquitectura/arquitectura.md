# Arquitectura

Fecha de redacción: 10-12-2026

Autor: Herberth

Resumen de la arquitectura de Tuki. Las decisiones que cambien algo de este documento se registran aquí.

```mermaid
flowchart LR
    App[App Android<br/>Compose] -->|HTTPS + JWT| GW[Tuki.Gateway<br/>YARP]
    GW --> ID[Tuki.Identity]
    GW --> FI[Tuki.Finance]
    ID --> DBI[(PostgreSQL<br/>identidad)]
    FI --> DBF[(PostgreSQL<br/>finanzas)]
```

## Servicios

- **Gateway:** entrada única; valida la sesión.
- **Identity:** autenticación y administración de tenants y usuarios.
- **Finance:** cuentas, categorías y movimientos; deja espacio para presupuestos y reportes.

## Capas del backend

Cada servicio es **un solo proyecto de C#**. Identity y Finance siguen las capas `Domain`, `Application`, `Infrastructure` y `Api`, pero como **capas lógicas**: la capa de cada clase la decide su **espacio de nombres**, no su carpeta ni un proyecto aparte. Las carpetas ordenan por tipo de archivo.

```text
backend/
├── Tuki.slnx
├── src/
│   ├── Tuki.Gateway/            YARP: entrada única en el puerto 8080
│   ├── Tuki.Identity/
│   │   ├── Controllers/
│   │   ├── Dtos/
│   │   ├── Models/
│   │   ├── Services/
│   │   ├── Interfaces/
│   │   ├── Data/
│   │   ├── Security/
│   │   └── Program.cs           arranque: registra las piezas de todas las capas
│   ├── Tuki.Finance/            igual que Tuki.Identity
│   └── Tuki.ServiceDefaults/    piezas web comunes, como los errores con code
└── tests/
    └── Tuki.Tests/              un solo proyecto de tests para todo el backend
```

Dónde va cada cosa y qué espacio de nombres lleva (en Finance, igual con `Tuki.Finance`):

| Carpeta | Qué guarda | Espacio de nombres (capa) |
| ------- | ---------- | ------------------------- |
| `Models/` | Entidades y reglas del negocio | `Tuki.Identity.Domain` |
| `Services/` | Casos de uso, una clase por caso | `Tuki.Identity.Application` |
| `Interfaces/` | Lo que los casos de uso necesitan de afuera, como un repositorio | `Tuki.Identity.Application` |
| `Data/` | `DbContext`, repositorios y migraciones de EF Core | `Tuki.Identity.Infrastructure` |
| `Security/` | Hash de contraseñas, emisión del JWT y lectura de la sesión | `Tuki.Identity.Infrastructure` |
| `Controllers/` | Controladores | `Tuki.Identity.Api` |
| `Dtos/` | Cuerpos de las peticiones y respuestas | `Tuki.Identity.Api` |

La tabla es la guía para no dudar, pero lo que manda es el espacio de nombres: un archivo de cualquier carpeta pertenece a la capa que declara. El IDE propone por defecto el nombre de la carpeta (`Tuki.Identity.Controllers`); hay que cambiarlo por el de la capa.

Reglas entre capas:

- `Api` depende de `Application`; `Infrastructure` implementa las interfaces de `Application`; `Domain` no depende de nada.
- `Domain` no referencia EF Core ni ASP.NET.
- Los controladores solo llaman a un caso de uso.
- `Program.cs` es el único lugar que conoce todas las capas, porque registra las implementaciones.
- `Tuki.ServiceDefaults` existe solo para no copiar el mismo código en el Gateway, Identity y Finance. `Domain` nunca lo usa.

Dentro de un mismo proyecto, el compilador no impide que una capa use otra. Lo impiden los tests de `backend/tests/Tuki.Tests/Architecture`: fallan si una capa depende de otra que no le corresponde, o si una clase queda fuera de los cuatro espacios de nombres de capa.

> **Decisión del 14-12-2026 (TK-25):** las capas son lógicas, separadas por espacio de nombres. Se descartó tener un proyecto por capa (cuatro por servicio), para mantener menos proyectos, y también usar una carpeta por capa, porque al equipo le sirve más ordenar por tipo de archivo (`Controllers`, `Models`, `Data`...). Las reglas entre capas no cambian; las vigila un test en vez del compilador.

## Multitenencia

Cada tabla de negocio lleva `tenant_id`. El tenant sale del token y se obtiene por `ITenantContext`; EF Core aplica un filtro global. Cada servicio valida el JWT por sí mismo, sin confiar solo en el Gateway. Un test automático crea dos tenants y comprueba que ninguno ve los datos del otro.

**Datos semilla.** Finance crea las cuentas y categorías semilla de un tenant la primera vez que ese tenant lo usa, y anota en `finance.tenant_seeds` qué versión recibió, para no repetirlas. Si más adelante se agregan otros datos semilla, llevan la versión siguiente y también les llegan a los tenants que ya existían. Así Identity no tiene que avisarle a Finance cuando nace un tenant, y los dos servicios siguen sin depender uno del otro. En Finance, todo caso de uso que lista o crea datos empieza por `ITenantSeeder`.

## Dinero

- Todo importe se guarda y se transmite como un **entero en centavos**, nunca como decimal. La moneda es única: el boliviano (Bs). Bs 12,50 se guarda como `1250`.
- Tipos: `long` en C# y `Long` en Kotlin. No se usa `decimal`, `double` ni `float` para dinero.
- Las columnas y propiedades de dinero terminan en `Cents` (por ejemplo, `InitialBalanceCents`). La API también transmite centavos.
- La conversión a bolivianos ocurre solo en la interfaz: al mostrar un importe y al leer lo que escribe la persona. Se aceptan hasta 2 decimales; con más se muestra un error y no se redondea en silencio.
- Los importes que escribe la persona pueden ser negativos (-10 es válido). Solo se rechazan los valores que no son un número o que tienen más de 2 decimales.
- Los saldos pueden ser negativos; un saldo negativo representa una deuda.

## Sesión obligatoria

Un interruptor por variable de entorno exige sesión en el Gateway: `Gateway__RequireSession`, encendido por defecto. En local puede apagarse. Fuera de desarrollo, el servicio se niega a arrancar si está apagado. Las rutas `/health` y `/auth` nunca piden sesión.

## App Android

Compose, un solo módulo Gradle, paquetes por función (`feature/<nombre>/{domain,data,ui}`), Koin, Retrofit y base local Room para modo offline con sincronización manual mediante `/api/v1/sync`. `domain` es Kotlin puro. Las pantallas hablan con un `ViewModel`, que llama a casos de uso. El contrato de API (OpenAPI) se publica antes de cada módulo y la app usa repositorios falsos hasta que el endpoint exista.

> **Decisión del 22-12-2026:** se habilita Room en Android y el endpoint aditivo `/api/v1/sync` en `Tuki.Finance` (con consentimiento de Herberth) para trabajar sin conexión y sincronizar manualmente desde la pestaña Más.

## Despliegue

Render Free con tres servicios web y una base PostgreSQL. Identity y Finance comparten esa base, cada uno en su propio esquema (`identity` y `finance`). La app se distribuye como APK en GitHub Releases. El Gateway desplegado y cómo se conecta la app están en [Backend](../../backend/README.md#backend-desplegado).
