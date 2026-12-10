---
name: documentar
description: Usar siempre que se vaya a crear, reescribir o editar un documento Markdown (.md) del proyecto Tuki, como guías, notas técnicas, especificaciones, decisiones de arquitectura o README de subcarpetas, aunque no se mencionen reglas de formato. No aplica al README.md de la raíz (ahí se usa readme-portada).
---

# Documentar en Tuki

Reglas de redacción de los documentos `.md` de Tuki. Es la versión del proyecto de la skill global `markdown-docs`: añade el **autor** debajo de la fecha. Si esta skill y la global se contradicen, manda esta.

**Fuera de su alcance:** el `README.md` de la raíz, que se redacta con la skill `readme-portada`. Los `README.md` de subcarpetas sí están incluidos.

## Cuándo se aplica

| Caso                                   | Qué aplicar                                                                                              |
| -------------------------------------- | -------------------------------------------------------------------------------------------------------- |
| Documento nuevo                        | Todas las reglas                                                                                         |
| Reescritura de un documento            | Consultar antes de sobrescribir su contenido; después, todas las reglas, con fecha y autor actualizados  |
| Edición puntual                        | Las reglas solo en lo que se edita; no renombrar, reestructurar ni cambiar fecha o autor sin pedirlo     |
| Archivo con formato de una herramienta | No se aplica: manda el formato de la herramienta                                                         |

Tienen formato de herramienta: `SKILL.md`, definiciones de agentes y subagentes, archivos de memoria, plantillas de GitHub (issues y pull requests) y archivos generados automáticamente.

## Antes de redactar: resolver ambigüedades

Consultar a la persona cuando no esté claro algo que cambie de forma importante el resultado: el tema, el alcance o el público; qué documentos existentes hay que referenciar; cómo debe llamarse el archivo; qué estructura usar si hay varias muy distintas. Hacer todas las preguntas de una vez, breves y concretas. No preguntar por detalles menores ni repetir lo ya respondido.

## Veracidad

- Escribir solo lo verificado en el código, en los archivos o con la persona.
- Lo que no se pudo verificar se pregunta o se marca como pendiente; no se rellena.
- Redactar en español, que es el idioma de la documentación del proyecto.

## Nombre del archivo

- En minúsculas, con palabras separadas por guiones, sin tildes ni caracteres especiales. Ejemplo: `guia-de-instalacion.md`.
- Excepción: los nombres fijados por convención se escriben tal cual: `README.md`, `CHANGELOG.md`, `CONTRIBUTING.md`, `LICENSE.md`, `SECURITY.md`, `CLAUDE.md`, `AGENTS.md`, `GEMINI.md`.

## Título, fecha y autor

- La primera línea es el único encabezado de nivel 1.
- El título es legible, con tildes y solo la primera palabra en mayúscula (salvo nombres propios). Corresponde al nombre del archivo; en los nombres por convención describe el contenido (en un `README.md` de subcarpeta, el nombre de la carpeta).
- Debajo va la fecha de redacción en formato día-mes-año con ceros a la izquierda. Usar la fecha actual del sistema; si no se conoce, consultarla con `date +%d-%m-%Y`.
- Después de la fecha, en otro párrafo, va el autor: la **persona del equipo** que desarrolló la documentación, no la herramienta ni el agente que escribió el texto.
- El nombre del autor se toma de `git config user.name`. Si está vacío o no corresponde a una persona del equipo, preguntar. Nombres del equipo: Herberth, Alejandro Garzon, Jorge Gonzales, Marcelo Llanos e Ivar Tarifa.
- En una reescritura se actualizan fecha y autor (pasa a ser quien reescribe); en una edición puntual se conservan ambos.

```markdown
# Guía de instalación

Fecha de redacción: 10-12-2026

Autor: Marcelo Llanos
```

## Referencias a otros documentos

- Enlazar con ruta relativa al archivo que contiene el enlace.
- El texto del enlace es el título legible del documento destino.
- Comprobar que el archivo destino existe. No inventar rutas: si no se conoce, consultar.

```markdown
Consulta la [Guía de instalación](../docs/guia-de-instalacion.md).
```

## Diagramas

Hay dos formas, según el tipo de diagrama:

- **Diagramas UML formales** (casos de uso, secuencia, despliegue): archivos `.puml` (PlantUML) dentro de `docs/diagramas/`, un diagrama por archivo. El documento que los necesite los enlaza; no se copian dentro del texto.
- **Modelo físico de base de datos:** archivos `.dbml` dentro de `docs/diagramas/base-de-datos/`, con tipos de C#. Las reglas y plantillas están en [Guía de diagramas](../../../docs/diagramas/guia-de-diagramas.md).
- **Flujos simples dentro de un documento** (estados, pasos de un proceso, vistas rápidas de arquitectura): Mermaid, en un bloque con la etiqueta `mermaid`.
- No usar arte ASCII ni imágenes para lo que PlantUML, DBML o Mermaid puedan representar.
- Un árbol de carpetas no es un diagrama: va en un bloque de código `text`.

````markdown
```mermaid
flowchart LR
    A[Inicio] --> B[Instalar dependencias] --> C[Ejecutar]
```
````

## Sin emojis

No usar emojis en ninguna parte del documento. Para resaltar, usar negrita o bloques de cita.

## Índice

- Incluirlo solo en documentos largos, como referencia a partir de 4 secciones de nivel 2.
- Va después del autor y antes del contenido.
- Cada enlace interno usa el ancla que genera GitHub: título en minúsculas, sin puntuación (se conservan los guiones), cada espacio convertido en guion y **las tildes y la ñ se conservan**.

| Encabezado                             | Ancla                              |
| -------------------------------------- | ---------------------------------- |
| `## Instalación`                       | `#instalación`                     |
| `## Solución de problemas`             | `#solución-de-problemas`           |
| `## Contenido unificado: contenido.ts` | `#contenido-unificado-contenidots` |

## Lista de verificación final

1. No quedaron ambigüedades sin consultar ni datos sin verificar.
2. El nombre del archivo cumple la regla o es una excepción por convención.
3. Hay un solo encabezado de nivel 1, en la primera línea.
4. La fecha está debajo del título, en formato día-mes-año, y el autor va después de la fecha.
5. Los enlaces relativos apuntan a archivos que existen y las anclas del índice coinciden con sus encabezados.
6. Los diagramas UML están en `.puml`, el modelo de datos en `.dbml` y los flujos simples en Mermaid.
7. No hay emojis.
8. El índice está solo si el documento es largo.
