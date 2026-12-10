---
name: iniciar-tarea
description: Usar al empezar a trabajar en un ticket de Jira (TK-N). Lee el ticket, resume los criterios de aceptación y crea la rama desde develop.
---

# Iniciar una tarea

1. Pedir la clave del ticket (`TK-N`) si la persona no la dio. Si el ticket es una sub-tarea, usar la rama de su ticket principal: las sub-tareas no tienen rama propia.
2. Leer el ticket con el MCP de Jira. Si no hay MCP, pedir que peguen el título, la descripción y los criterios de aceptación.
3. Resumir en pocas líneas qué hay que hacer y qué criterios deben cumplirse. Si algo es ambiguo, preguntar antes de seguir.
4. Comprobar que el árbol de trabajo está limpio (`git status`). Si no lo está, avisar y no continuar.
5. Actualizar y partir de `develop`: `git switch develop` y `git pull`.
6. Crear la rama `tipo/TK-N-descripcion`, con tipo en inglés (`feat`, `fix`, `docs`, `chore`, `refactor`, `test`, `ci`) y descripción corta en minúsculas con guiones. Ejemplo: `feat/TK-12-saldo-inicial`.
7. Proponer el primer paso pequeño. Dividir el trabajo en commits pequeños desde el inicio.

Nunca trabajar en `develop` ni en `master`. No hacer push.
