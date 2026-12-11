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

En Identity y Finance: `Api` depende de `Application`; `Infrastructure` implementa las interfaces de `Application`; `Domain` no depende de nada. `Domain` no referencia EF Core ni ASP.NET. Los controladores solo llaman a un caso de uso.

## Multitenencia

Cada tabla de negocio lleva `tenant_id`. El tenant sale del token y se obtiene por `ITenantContext`; EF Core aplica un filtro global. Cada servicio valida el JWT por sí mismo, sin confiar solo en el Gateway. Un test automático crea dos tenants y comprueba que ninguno ve los datos del otro.

## Dinero

- Todo importe se guarda y se transmite como un **entero en centavos**, nunca como decimal. La moneda es única: el boliviano (Bs). Bs 12,50 se guarda como `1250`.
- Tipos: `long` en C# y `Long` en Kotlin. No se usa `decimal`, `double` ni `float` para dinero.
- Las columnas y propiedades de dinero terminan en `Cents` (por ejemplo, `InitialBalanceCents`). La API también transmite centavos.
- La conversión a bolivianos ocurre solo en la interfaz: al mostrar un importe y al leer lo que escribe la persona. Se aceptan hasta 2 decimales; con más se muestra un error y no se redondea en silencio.
- Los importes que escribe la persona pueden ser negativos (-10 es válido). Solo se rechazan los valores que no son un número o que tienen más de 2 decimales.
- Los saldos pueden ser negativos; un saldo negativo representa una deuda.

## Sesión obligatoria

Un interruptor por variable de entorno exige sesión en el Gateway. En local puede apagarse. En producción, el servicio se niega a arrancar si está apagado.

## App Android

Compose, un solo módulo Gradle, paquetes por función (`feature/<nombre>/{domain,data,ui}`), Koin, Retrofit y sin base local. `domain` es Kotlin puro. Las pantallas hablan con un `ViewModel`, que llama a casos de uso. El contrato de API (OpenAPI) se publica antes de cada módulo y la app usa repositorios falsos hasta que el endpoint exista.

## Despliegue

Render Free con tres servicios web y una base PostgreSQL. La app se distribuye como APK en GitHub Releases.
