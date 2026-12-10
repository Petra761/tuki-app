<div align="center">
  <h1>TUKI</h1>

  <p><strong>Aplicación Android de finanzas personales con cuentas, ingresos y gastos, y un backend multitenant.</strong></p>

  <p>
    <a href="https://kotlinlang.org/docs/home.html"><img src="./docs/assets/tech/kotlin.svg" alt="Documentación de Kotlin" height="64" /></a>
    <a href="https://developer.android.com/develop/ui/compose"><img src="./docs/assets/tech/android.svg" alt="Documentación de Jetpack Compose" height="64" /></a>
    <a href="https://learn.microsoft.com/es-es/dotnet/"><img src="./docs/assets/tech/dotnet.svg" alt="Documentación de .NET" height="64" /></a>
    <a href="https://www.postgresql.org/docs/"><img src="./docs/assets/tech/postgresql.svg" alt="Documentación de PostgreSQL" height="64" /></a>
  </p>
</div>

---

## Estado

El proyecto está en construcción: por ahora el repositorio contiene la base de trabajo (reglas, documentación y herramientas de agentes). El código de la app y del backend llega con los tickets del sprint 1, y esta portada se completará con los comandos para levantarlo.

---

## Qué hace

Metas de la primera entrega:

- Inicio de sesión.
- Registro de ingresos y gastos.
- Datos separados por tenant: cada usuario ve solo lo suyo.
- Cuentas, categorías y pantalla de inicio, si el plazo lo permite.

---

## Cómo funciona

La app Android habla con un Gateway que valida la sesión y reparte las peticiones a dos servicios.

```mermaid
flowchart LR
    App[App Android] -->|HTTPS + JWT| GW[Tuki.Gateway]
    GW --> ID[Tuki.Identity]
    GW --> FI[Tuki.Finance]
    ID --> DBI[(PostgreSQL identidad)]
    FI --> DBF[(PostgreSQL finanzas)]
```

---

## Dónde está

- `android/`: app Android (Kotlin y Compose).
- `backend/`: Gateway, Identity y Finance en .NET 10.
- `docs/`: proceso del equipo, arquitectura y producto.
- `agentes/`: skills y subagentes compartidos para las herramientas de código con agentes.

---

## Más detalle

- [Guía de contribución](./CONTRIBUTING.md)
- [Arquitectura](./docs/arquitectura/arquitectura.md)
- [Flujo de trabajo con git](./docs/proceso/git-y-commits.md)
- [Historias de usuario y tickets](./docs/producto/historias-de-usuario.md)

---

<div align="center">
  <p>Proyecto universitario del equipo Tuki</p>
</div>
