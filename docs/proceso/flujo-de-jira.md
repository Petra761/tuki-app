# Flujo de Jira

Fecha de redacción: 10-12-2026

Autor: Herberth

Estados de un ticket y lo que los mueve. Las transiciones se automatizan con GitHub Actions y la API de Jira; hasta que esas automatizaciones existan (tickets del sprint 1), se mueven a mano.

```mermaid
flowchart TD
    A[Por hacer] -->|Se crea la rama TK-N| B[En progreso]
    B -->|PR marcado como listo| C[En revisión]
    C -->|PR fusionado| D[Hecho]
    C -->|Cambios pedidos o PR cerrado| B
```

| Evento | Estado del ticket |
| ------ | ----------------- |
| Crear la rama con la clave del ticket | En progreso |
| Subir la rama a `origin` | Se crea un PR en borrador hacia `develop` |
| Marcar el PR como listo | En revisión, con el Scrum Master como revisor |
| Fusionar el PR | Hecho |
| Cerrar el PR sin fusionar o pedir cambios | En progreso |

La notificación al canal del equipo no se automatiza: se avisa a mano por WhatsApp.
