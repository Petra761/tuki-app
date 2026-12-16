# Guía de contribución

Fecha de redacción: 10-12-2026

Autor: Herberth

Reglas generales que todo el equipo consulta sin buscar en `docs/`.

## Antes de empezar

1. Toma un ticket de Jira (clave `TK-N`) y lee sus criterios de aceptación.
2. Crea tu rama desde `develop`: `tipo/TK-N-descripcion`, por ejemplo `feat/TK-12-saldo-inicial`. Solo los tickets principales llevan rama; las sub-tareas se hacen en la rama de su ticket.
3. Trabaja con commits pequeños. Detalle en [Git y commits](./docs/proceso/git-y-commits.md).

## Antes de subir la rama

Corre la verificación completa (formato, lint, build y tests) desde la raíz del repositorio:

```bash
./gradlew verificar
```

En Windows: `gradlew verificar`. Revisa la app y el backend. Si tu cambio toca solo una parte, basta con la suya:

| Comando | Qué revisa | Qué necesita |
| ------- | ---------- | ------------ |
| `./gradlew verificarApp` | La app | El SDK de Android, que Android Studio configura al abrir el proyecto |
| `./gradlew verificarBackend` | El backend | .NET 10 y Docker en marcha |

Si falla el formato de Kotlin, este comando lo corrige (el del backend está en [su guía](./backend/README.md#antes-de-subir-un-cambio)):

```bash
./gradlew spotlessApply
```

## Pull requests

- Un PR por ticket, hacia `develop`, con la clave del ticket en el título y en la descripción.
- Títulos y commits en Conventional Commits: `feat(accounts): agrega saldo inicial`.
- El CI corre en cada PR, no al subir una rama sin PR, y tiene que quedar en verde. Revisa solo la parte que cambió: la app, el backend o las dos.
- PR pequeño: si pasa de unas 400 líneas, divide el trabajo.
- Solo el Scrum Master aprueba y fusiona. Nadie hace push a `develop` ni a `master`.

## Comandos rápidos de git

Guardar trabajo sin commitear y recuperarlo:

```bash
git stash
git stash pop
```

Ver en qué rama estás y qué cambió:

```bash
git status
git branch --show-current
```

## Documentar

Todo documento `.md` sigue la skill `documentar` (fecha de redacción y autor debajo del título). Detalle en [AGENTS.md](./AGENTS.md).

## Trabajo con agentes

Usa las skills de `agentes/skills/` (`iniciar-tarea`, `commit-pequeno`, `preparar-pr`, `documentar`) y entiende cada cambio antes de entregarlo: el subagente `tutor` explica lo que se hizo. Las reglas para agentes están en [AGENTS.md](./AGENTS.md).

## Secretos

El repositorio es público. Nunca subas `.env`, claves ni tokens. Cada persona guarda sus tokens en su equipo.

El CI busca secretos en cada commit del PR. Si encuentra uno de verdad, ya es público aunque borres el commit:

1. Cambia esa clave en el servicio que la usa.
2. Avisa al Scrum Master.
3. Quítala del código.

Si es un valor inventado, agrégalo a las excepciones de [.gitleaks.toml](./.gitleaks.toml) con el motivo.
