# Git y commits

Fecha de redacción: 10-12-2026

Autor: Herberth

## Ramas

- `master` es producción. A `master` solo llega un PR desde `develop`, y cada uno lleva una versión semver nueva en su título; la primera es `v0.1.0`.
- `develop` es la rama de integración. Nadie hace push directo.
- Cada trabajo parte de `develop` en una rama `tipo/TK-N-descripcion`, con tipo en inglés (`feat`, `fix`, `docs`, `chore`, `refactor`, `test`, `ci`) y descripción corta con guiones.
- Solo los tickets principales tienen rama. Las sub-tareas se trabajan en la rama del ticket principal.
- Fusionar un PR borra la rama en `origin`.

## Commits

Conventional Commits con alcance, pequeños. Prefijo y alcance en inglés; descripción en español, en minúsculas y sin punto final.

```text
feat(accounts): agrega saldo inicial
fix(auth): corrige la expiración del token
docs(proceso): documenta la escala de story points
```

Divide un commit cuando pasa de unos 10 archivos o 300 líneas, o mezcla temas.

### Coautoría

La línea `Co-Authored-By` solo va en los commits de merge y en la descripción de los PR. Los commits normales llevan únicamente a su autor, aunque un agente haya ayudado a escribirlos.

## Pull requests

- Un PR por ticket principal, hacia `develop`.
- Título en Conventional Commits y clave `TK-N` en la descripción.
- En la descripción: `Closes TK-N` solo si el ticket queda resuelto del todo; si avanza en parte, `Refs TK-N`.
- Solo el Scrum Master aprueba y fusiona. El CI debe estar en verde.
- GitHub lo exige en `develop` y `master` con dos reglas, guardadas en `.github/rulesets/`: una pide PR y CI en verde, sin excepciones; la otra pide la aprobación del Scrum Master, que es el único que puede saltársela para fusionar sus propios PR.

## Archivos que no se suben

El `.gitignore` excluye lo que sirve solo en el equipo de cada persona: la carpeta `temp/` (almacenamiento temporal y pruebas), los archivos `notas.md` y `notas.txt` (apuntes sin importancia) y el documento local de bases del proyecto. Como el repositorio es público, estas rutas nunca deben contener secretos que alguien espere conservar: ignorar un archivo no lo protege si se mueve a otra ruta.
