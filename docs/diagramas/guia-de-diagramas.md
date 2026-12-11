# Guía de diagramas

Fecha de redacción: 10-12-2026

Autor: Herberth

Cómo se documentan los diagramas de Tuki: dónde van, cómo se nombran y qué formato usan.

## Contenido

- [Carpetas y formatos](#carpetas-y-formatos)
- [Casos de uso](#casos-de-uso)
- [Diagramas de secuencia](#diagramas-de-secuencia)
- [Diagrama de despliegue](#diagrama-de-despliegue)
- [Modelo físico de base de datos](#modelo-físico-de-base-de-datos)
- [Cómo verlos](#cómo-verlos)

## Carpetas y formatos

| Diagrama | Carpeta | Formato |
| -------- | ------- | ------- |
| Casos de uso | `docs/diagramas/casos-de-uso/<modulo>/` | `.puml` (PlantUML) |
| Secuencia | `docs/diagramas/secuencia/` | `.puml` |
| Despliegue | `docs/diagramas/despliegue/` | `.puml` |
| Modelo físico de base de datos | `docs/diagramas/base-de-datos/` | `.dbml` |

- Un diagrama por archivo. Nombre en minúsculas con guiones, sin tildes, igual que el caso, flujo o servicio que representa: `crear-una-cuenta.puml`.
- Los textos visibles del diagrama (actores, casos, mensajes) van en español. Los identificadores técnicos (tablas, columnas, clases) van como en el código.
- Cada archivo `.puml` empieza con `@startuml` y un `title`; termina con `@enduml`.
- Los flujos simples dentro de un documento pueden seguir en Mermaid; los diagramas de esta guía no.

## Casos de uso

**Un diagrama por caso de uso**, no uno solo que los junte. Cada caso de uso corresponde a una historia de usuario de Jira (por ejemplo, "Crear una cuenta"). Los módulos son `autenticacion`, `cuentas`, `categorias`, `movimientos` e `inicio`.

Cada diagrama muestra el actor, el caso de uso y, si aplica, los casos que incluye (`<<include>>`) o extiende (`<<extend>>`), dentro del límite del sistema "Tuki".

```text
@startuml
title Crear una cuenta
left to right direction
actor "Usuario" as U
rectangle "Tuki" {
  usecase "Crear una cuenta" as UC1
  usecase "Validar los datos de la cuenta" as UC2
}
U --> UC1
UC1 .> UC2 : <<include>>
@enduml
```

## Diagramas de secuencia

Un diagrama por flujo importante: iniciar sesión, validación del token en el Gateway, crear una cuenta, registrar un movimiento y aislamiento por tenant. Los participantes son los de la arquitectura (App, Gateway, Identity, Finance, base de datos). Detalle de la arquitectura en [Arquitectura](../arquitectura/arquitectura.md).

## Diagrama de despliegue

Muestra dónde corre cada pieza: la app en el dispositivo Android, los tres servicios web y las dos bases PostgreSQL en Render, y el APK en GitHub Releases.

## Modelo físico de base de datos

Se escribe en DBML, **con tipos de C#** en lugar de tipos SQL, para que coincida con las entidades del backend. Un archivo por base de datos: `identity.dbml` y `finance.dbml`.

| Tipo C# | Uso |
| ------- | --- |
| `Guid` | Identificadores y `TenantId` |
| `string` | Texto |
| `long` | Dinero, siempre en centavos (nunca `decimal`) |
| `DateTime` | Fecha y hora |
| `DateOnly` | Fecha sin hora |
| `bool` | Verdadero o falso |
| `int` | Enteros |

- Los nombres de tablas y columnas se escriben como las entidades de C# (`PascalCase`).
- Las columnas de dinero son `long` y terminan en `Cents`. Ver [Arquitectura](../arquitectura/arquitectura.md#dinero).
- Toda tabla de negocio incluye `TenantId` (`Guid`, obligatorio), como exige la arquitectura.
- Se anotan las claves primarias, las foráneas, los índices y lo que sea único o no nulo.

```dbml
Table Accounts {
  Id Guid [pk]
  TenantId Guid [not null]
  Name string [not null]
  InitialBalanceCents long [not null]
  CreatedAt DateTime [not null]

  indexes {
    (TenantId, Name) [unique]
  }
}
```

## Cómo verlos

- `.puml`: con la extensión de PlantUML de tu editor o con una herramienta de PlantUML instalada en tu equipo. No pegues diagramas con datos sensibles en servicios en línea.
- `.dbml`: con una herramienta que lea DBML, como dbdiagram.io. El DBML de Tuki no contiene datos reales.
