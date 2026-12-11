# Historias de usuario

Fecha de redacción: 10-12-2026

Autor: Herberth

Este documento define cómo se redactan las historias de usuario y los demás tickets de Tuki. Las historias, tareas y bugs viven en Jira con el prefijo `TK-`; este archivo solo fija las reglas y las plantillas.

## Contenido

- [Tipos de ticket](#tipos-de-ticket)
- [Plantilla de historia](#plantilla-de-historia)
- [Reglas para redactar historias](#reglas-para-redactar-historias)
- [Plantilla de tarea](#plantilla-de-tarea)
- [Plantilla de bug](#plantilla-de-bug)
- [Criterios comunes del frontend](#criterios-comunes-del-frontend)
- [Story points y sub-tareas](#story-points-y-sub-tareas)

## Tipos de ticket

Una historia describe una necesidad de una persona usuaria. Lo que no lo es se registra como tarea (trabajo técnico o de proceso) o como bug (algo que ya existe y falla). El detalle de tipos, ramas y estados está en [Scrum en Tuki](../proceso/scrum.md).

## Plantilla de historia

En Jira, el **título** del ticket es el título corto y la **descripción** sigue esta plantilla. La clave (`TK-XX`) la asigna Jira.

```markdown
**Como** <rol>

**quiero** <acción concreta>

**para** <beneficio o motivo>

## Criterios de aceptación

- [ ] Criterio verificable 1
- [ ] Criterio verificable 2
- [ ] Criterio verificable 3

## Notas técnicas (opcional)

Detalles de implementación relevantes, si los hay.
```

## Reglas para redactar historias

- Las tres líneas **Como**, **quiero** y **para** van en párrafos separados (con una línea en blanco entre ellas) para que se vean en líneas distintas al mostrar el Markdown.
- Cada historia representa **una sola necesidad**. Si describe más de una acción independiente entre sí (por ejemplo, "quiero registrarme y crear una cuenta"), se separa en dos historias.
- El título corto debe alcanzar para identificar la historia sin leer el detalle. Empieza con un verbo en infinitivo: "Crear una cuenta".
- Los criterios de aceptación deben ser verificables: se puede marcar cada uno como cumplido o no cumplido sin ambigüedad. Evitar palabras como "rápido", "fácil" o "adecuado".
- El rol es una persona real del sistema ("usuario", "administrador de tenant"), no "el sistema".
- Entre 2 y 6 criterios propios por historia, sin contar los comunes del frontend. Más de 6 suele indicar que hay que dividirla.
- Las notas técnicas orientan, no sustituyen a los criterios.

## Plantilla de tarea

```markdown
## Objetivo

Qué se quiere lograr y por qué hace falta.

## Criterios de aceptación

- [ ] Criterio verificable 1
- [ ] Criterio verificable 2
```

## Plantilla de bug

```markdown
## Pasos para reproducirlo

1. Paso 1
2. Paso 2

## Resultado esperado

Qué debería pasar.

## Resultado actual

Qué pasa en realidad (con captura o mensaje de error si hay).

## Entorno

App o backend, versión o rama, dispositivo.
```

## Criterios comunes del frontend

Toda historia o tarea que toque pantallas de la app lleva, además de sus criterios propios, el criterio "Cumple los criterios de UX del proyecto". Ese criterio común no cuenta en el límite de 6. Usar la app no debe ser un dolor:

- Cada pantalla muestra solo la información necesaria para lo que la persona viene a hacer; nada de relleno, textos decorativos ni datos repetidos.
- Pocos pasos y pocos toques: lo más frecuente va primero y a la vista.
- Valores por defecto sensatos (por ejemplo, la fecha de hoy al registrar un movimiento).
- Los campos de monto abren el teclado numérico que admite el signo menos y el decimal.
- Los errores se muestran junto al campo que falló, en lenguaje claro y diciendo cómo corregirlo.
- Los estados de carga, vacío y error están siempre cubiertos y son breves.
- Se evita confirmar lo que se puede deshacer; solo se pide confirmación en acciones destructivas.

## Story points y sub-tareas

- Los story points estiman la magnitud del ticket con la escala 1, 2, 3 y 5. Detalle en [Scrum en Tuki](../proceso/scrum.md).
- Un ticket que supera 5 puntos o describe más de una cosa se separa en tickets distintos o se divide en sub-tareas.
- Solo los tickets principales tienen rama; las sub-tareas se trabajan en la rama del ticket principal.
