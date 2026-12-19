# Scrum en Tuki

Fecha de redacción: 10-12-2026

Autor: Herberth

## Roles

| Persona | Rol |
| ------- | --- |
| Herberth | Scrum Master y Product Owner |
| Alejandro Garzon, Jorge Gonzales, Marcelo Llanos, Ivar Tarifa | Equipo de desarrollo |

## Sprints

| Sprint | Fechas | Enfoque |
| ------ | ------ | ------- |
| 1 | 10 al 13 de diciembre | Arranque del equipo, esqueletos, autenticación, contrato de API y `DESIGN.md` |
| 2 | 14 al 17 de diciembre | Módulos de la app contra el backend |
| 3 | 18 al 21 de diciembre | Base del APK funcional y desplegada en la nube. Dura solo el fin de semana; las implementaciones que pide la materia llegan después como tickets nuevos |

- Planificación el primer día de cada sprint.
- Daily asincrónico en WhatsApp: un mensaje al día.
- Revisión y retrospectiva en Discord el último día del sprint.

## Tipos de ticket

Todo se registra en Jira con el prefijo `TK-`.

| Tipo | Para qué | Lleva rama |
| ---- | -------- | ---------- |
| Historia | Una necesidad de una persona usuaria, redactada según [Historias de usuario](../producto/historias-de-usuario.md) | Sí |
| Tarea | Trabajo técnico o de proceso que no es una historia (CI, configuración, documentación) | Sí |
| Bug | Algo que ya existe y no se comporta como debe | Sí |
| Sub-tarea | Parte de una historia, tarea o bug que se hace dentro de él | No |

Para no llenar GitHub de ramas, **solo los tickets principales tienen rama**. Las sub-tareas se hacen como commits de la rama de su ticket principal.

## Story points

Los puntos estiman la magnitud del ticket (trabajo, complejidad e incertidumbre), no las horas exactas. Escala Fibonacci acotada:

| Puntos | Magnitud |
| ------ | -------- |
| 1 | Menos de una hora, sin incertidumbre |
| 2 | Medio día |
| 3 | Casi un día |
| 5 | Un día completo |
| 8 | Un día y medio a dos días; solo para un flujo completo, con sub-tareas |

- Ningún ticket supera dos días de trabajo: **el máximo es 8**.
- Un ticket de más de 5 puntos se divide en sub-tareas, para que el avance se vea día a día.
- Si un ticket describe más de una cosa independiente o su estimación supera 8, se separa en tickets distintos.
- Se separa en tickets distintos cuando las partes tienen valor por separado o las hacen personas distintas. Se usan sub-tareas cuando son pasos del mismo trabajo que una sola persona completa en una sola rama.
- Los puntos se asignan al ticket principal; las sub-tareas no llevan puntos.
- Un PR de más de unas 400 líneas es señal de que el ticket debía dividirse.
