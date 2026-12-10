---
name: readme-portada
description: Usar siempre que se vaya a crear, rehacer, mejorar o actualizar el README.md de la raíz de un proyecto, aunque el usuario solo diga "haz el readme" o "/readme-portada".
---

# README de portada

El `README.md` de la raíz es la **portada del proyecto y un manual breve para levantarlo**. Su lector principal es un desarrollador que llega por primera vez, incluido el autor meses después.

**Regla principal:** cada bloque ayuda a entender qué es el proyecto o a ponerlo a funcionar. Lo demás va en `docs/` y se enlaza.

## Antes de escribir

1. Leer el README actual, los manifiestos de dependencias, los scripts, la configuración de despliegue, los ejemplos de variables de entorno y `docs/`.
2. Si ya hay un README, pedir aprobación antes de reemplazarlo.
3. Preguntar solo lo que el repositorio no responde y cambie el resultado. Si el lector es otro (cliente, reclutador), confirmarlo: cambia el contenido.

## Estructura

En este orden, con estos nombres adaptados al idioma del proyecto. Se omite la sección que no aporte en ese proyecto.

| Bloque        | Contenido                                                       | Límite                       |
| ------------- | --------------------------------------------------------------- | ---------------------------- |
| Portada       | Logo, nombre, qué es en una frase y tecnologías, todo centrado  | Una frase, 3 a 6 tecnologías |
| Qué hace      | Lo que el proyecto permite hacer, no cómo está programado       | Hasta 4 puntos de una línea  |
| Levantarlo    | Requisitos, comandos en orden, dirección local y otros comandos | Solo lo necesario            |
| Cómo funciona | Una frase y un diagrama Mermaid                                 | Un diagrama, hasta 8 nodos   |
| Dónde está    | Carpetas principales con una descripción corta                  | Hasta 8 líneas               |
| Despliegue    | Dónde y cómo se publica                                         | Hasta 4 líneas y el enlace   |
| Más detalle   | Enlaces a la documentación más útil                             | Hasta 5 enlaces              |
| Pie           | Centrado: proyecto o equipo y, si se conoce, lugar o autor      | Una línea                    |

Referencia de tamaño: unas 120 líneas. Las secciones van separadas con `---`.

## Portada

```html
<div align="center">
  <img src="./docs/assets/logo.png" alt="Nombre del proyecto" width="320" />

  <h1>NOMBRE DEL PROYECTO</h1>

  <p><strong>Qué es, en una sola frase.</strong></p>

  <p>
    <a href="https://react.dev/learn"
      ><img
        src="./docs/assets/tech/react.svg"
        alt="Documentación de React"
        height="64"
    /></a>
  </p>
</div>
```

- Logo: un archivo del repositorio. Si no hay, empezar por el nombre; no usar banners generados por servicios externos.
- Si el logo tiene tanto margen que deja un hueco, proponer una copia recortada sin modificar el original.

## Tecnologías

Iconos medianos en una fila, con el nombre debajo, sin cajas, bordes, tablas ni versiones. Cada icono enlaza a la documentación oficial de esa tecnología. No usar insignias de shields.io.

- Solo lo que define al proyecto: tecnologías principales y plataforma. Un contexto que no sea tecnología (por ejemplo, la asignatura) va en la frase de la portada.
- Generar un SVG por tecnología con `scripts/generar-iconos.py`, que está en la carpeta de esta skill. Ejecutarlo desde la raíz del proyecto:

```bash
python3 <carpeta-de-la-skill>/scripts/generar-iconos.py docs/assets/tech "react|React|https://cdn.jsdelivr.net/gh/devicons/devicon@v2.17.0/icons/react/react-original.svg"
```

- Iconos: devicon con la versión fija en la URL; si falta o no se ve en fondo oscuro, `https://cdn.simpleicons.org/<slug>/<color-hex>`. El SVG generado incluye el icono, así que no depende de esos servicios al mostrarse.
- Escribir cada `<a>` y su `<img>` en la misma línea, sin espacios entre las etiquetas, para evitar subrayados sueltos.
- Comprobar que cada enlace es el oficial y responde, y revisar la fila en fondo oscuro, que es el uso más común.

## Manual para levantarlo

- Cada comando existe en el proyecto y va en un bloque `bash`, desde la carpeta que se indique.
- Requisitos: la versión mínima más estricta que declaren las dependencias o el proyecto.
- Incluir la instalación en cada carpeta que la necesite, y las variables de entorno diciendo si son obligatorias.
- Comprobar los comandos, idealmente en un clon limpio. Decir al usuario lo que no se probó.
- Nunca copiar valores de `.env` ni secretos.

## Veracidad

- Solo lo comprobado en el repositorio o confirmado por el usuario. Las funciones planeadas se marcan como futuras o se omiten.
- Que exista una configuración de despliegue no prueba que el sitio esté publicado: no afirmarlo ni inventar direcciones.
- Si hay configuraciones o documentos que se contradicen, preguntar cuál es el vigente.
- No declarar una licencia que el repositorio no tenga.
- Los enlaces son relativos y apuntan a archivos que existen.

## Estilo

- **Nunca emojis**, en ninguna parte: ni títulos, listas, tablas, diagramas ni pie.
- Diagramas en Mermaid, no en arte ASCII.
- Sin fecha de redacción, índice ni secciones numeradas.
- Frases cortas.

## Fuera del README

Tablas de todas las rutas o endpoints, historias de usuario, listas del stack que repiten los iconos de la portada, árboles completos de carpetas, guías largas de ramas o despliegue, y porcentajes de "salud" o avance.

Las reglas de `documentar` no aplican a este archivo.
