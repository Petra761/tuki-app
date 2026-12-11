# Skills oficiales de Android

Fecha de redacción: 11-12-2026

Autor: Herberth

Tuki incluye dos skills de Google para que los agentes trabajen con prácticas actuales de Android. Se copiaron tal cual desde el repositorio oficial; no se modificaron.

## Origen

| Dato | Valor |
| ---- | ----- |
| Repositorio | [android/skills](https://github.com/android/skills) |
| Commit copiado | `3b5552aefa4cdf0fe5996a002ff4dea7f0e14fe9` (08-12-2026, versión 1.0.26) |
| Autor | Google LLC |
| Licencia | Apache 2.0; el texto va en el `LICENSE.txt` de cada skill |
| Documentación | [Overview of Android skills](https://developer.android.com/tools/agents/android-skills) |

## Skills incluidas

| Skill | Para qué sirve | Cuándo se usa |
| ----- | -------------- | ------------- |
| `jetpack-compose-performance` | Audita código Compose para reducir recomposiciones y tirones | Al revisar pantallas ya escritas |
| `navigation-3` | Guía y recetas de Navigation 3, incluida la navegación condicional por sesión y su versión con Koin | Al crear la navegación de la app |

Quedaron fuera, por ahora:

- `agp-9-upgrade`: sirve para migrar de AGP 8 a 9, y Tuki nació en AGP 9.
- `testing-setup`: choca con reglas del proyecto (pide crear `AGENTS.md` y `docs/testing.md`, y propone una pila de pruebas pesada para el plazo del proyecto).

## Cómo están guardadas

Como el resto de las skills, la fuente está en `agentes/skills/` y la copia que lee Claude Code en `.claude/skills/`. Las dos deben ser idénticas hasta que exista `sincronizarAgentes`.

## Cómo actualizarlas

1. Clonar el repositorio oficial en `temp/`.
2. Leer los cambios de cada skill antes de copiarla, porque son instrucciones que seguirán los agentes del equipo.
3. Reemplazar la carpeta en `agentes/skills/` y en `.claude/skills/`, y actualizar el commit de la tabla de origen.

Las skills de este repositorio no se instalan con el complemento de Claude Code ni con la CLI de Android, porque eso las dejaría solo en el equipo de cada persona.
