<div align="center">
  <img src="./docs/assets/marca/hero.png" alt="Tuki" width="640" />

  <p><strong>App Android de finanzas personales que funciona sin internet, con un servidor propio que guarda la copia.</strong></p>

  <p>
    <a href="https://kotlinlang.org/docs/home.html"><img src="./docs/assets/tech/kotlin.svg" alt="Documentación de Kotlin" height="64" /></a>
    <a href="https://developer.android.com/develop/ui/compose"><img src="./docs/assets/tech/android.svg" alt="Documentación de Jetpack Compose" height="64" /></a>
    <a href="https://learn.microsoft.com/es-es/dotnet/"><img src="./docs/assets/tech/dotnet.svg" alt="Documentación de .NET" height="64" /></a>
    <a href="https://www.postgresql.org/docs/"><img src="./docs/assets/tech/postgresql.svg" alt="Documentación de PostgreSQL" height="64" /></a>
  </p>
</div>

---

## Qué hace

- Registra gastos e ingresos por categoría, en bolivianos.
- Separa el dinero en cuentas: efectivo, tarjeta, billetera digital y personas que deben o a quienes se les debe.
- Muestra el balance y en qué se gastó cada mes, con lista, calendario, buscador y filtros.
- Guarda todo en el celular y lo sincroniza con un toque cuando hay internet.

**Para usarla:** [descarga el APK](https://github.com/Petra761/tuki-app/releases/latest/download/tuki.apk) en un celular con Android 8 o superior.

---

## Levantarlo

Necesitas el SDK de .NET 10, Docker, el SDK de Android (lo instala Android Studio) y un celular con la depuración USB activada.

### Servidor

Desde la carpeta `backend/`. Copia las variables de entorno, que son obligatorias; el ejemplo trae valores para desarrollo:

```bash
cp .env.example .env
```

Levanta PostgreSQL:

```bash
docker compose up -d --wait
```

Arranca cada servicio en su propia terminal:

```bash
dotnet run --project src/Tuki.Gateway
```

```bash
dotnet run --project src/Tuki.Identity
```

```bash
dotnet run --project src/Tuki.Finance
```

Comprueba que `http://localhost:8080/api/v1/health` responde `{"status":"ok"}`. Los usuarios de prueba y el acceso con Google y GitHub están en la [guía del backend](./backend/README.md).

### App

Desde la raíz, con el celular conectado por USB. El primer comando hace que el celular llegue al servidor de tu PC:

```bash
adb reverse tcp:8080 tcp:8080
```

```bash
./gradlew :app:installDebug
```

Si ya tienes la app publicada, desinstálala antes: su firma es distinta.

### Revisar todo

Formato, lint, build y pruebas de la app y del servidor, desde la raíz:

```bash
./gradlew verificar
```

---

## Cómo funciona

La app lee y guarda en el celular; al sincronizar, el Gateway revisa la sesión y pasa el pedido al servicio que corresponde.

```mermaid
flowchart LR
    App[App Android] <--> Local[(Base local)]
    App -->|HTTPS + JWT| GW[Tuki.Gateway]
    GW --> ID[Tuki.Identity]
    GW --> FI[Tuki.Finance]
    ID --> DB[(PostgreSQL)]
    FI --> DB
```

---

## Dónde está

- `android/`: app Android, en Kotlin y Compose.
- `backend/`: Gateway, Identity y Finance, en .NET 10.
- `docs/`: arquitectura, diagramas, proceso del equipo, informe y presentación.
- `agentes/`: skills y subagentes para las herramientas de código con agentes.

---

## Despliegue

- **Servidor:** en Render, que lo actualiza con cada cambio en `master`. [Comprobar su estado](https://tuki-gateway.onrender.com/api/v1/health); si estaba inactivo, tarda cerca de un minuto en responder.
- **App:** el APK firmado se publica en [GitHub Releases](https://github.com/Petra761/tuki-app/releases/latest).

---

## Más detalle

- [Informe del proyecto](./docs/presentables/informe/informe-del-proyecto-tuki.md) y [presentación](./docs/presentables/presentacion/README.md)
- [Arquitectura](./docs/arquitectura/arquitectura.md)
- [Guía del backend](./backend/README.md)
- [Contrato de la API](./docs/api/contrato-de-api.md)
- [Guía de contribución](./CONTRIBUTING.md)

---

<div align="center">
  <p>Equipo Tuki · Tarija, Bolivia</p>
</div>
