# Reglas para agentes de código

Estas reglas valen para cualquier herramienta (opencode, Antigravity, Cursor, Copilot, Claude Code). Si hay un `AGENTS.md` más cercano al archivo que editas (`backend/`, `android/`), ese manda en su área.

## Proyecto

Tuki es una app de finanzas personales: app Android con Compose y backend .NET 10 (Gateway, Identity, Finance). Monorepo. Contexto y reglas del equipo en [CONTRIBUTING.md](./CONTRIBUTING.md) y `docs/`.

## Reglas

- Trabaja solo en una rama `tipo/TK-N-descripcion`, nunca en `develop` ni en `master`.
- Puedes hacer commits en esa rama. No agregues `Co-Authored-By` a los commits normales: solo va en commits de merge y en la descripción del PR. El push y el PR los hace la persona, tras revisar el diff.
- Nunca hagas `force push`, borres ramas, toques `.env` o secretos, ni cambies el CI o este archivo sin aprobación.
- Antes de dar una tarea por terminada, corre formato, lint, build y tests (`./gradlew verificar`).
- Lee primero los criterios de aceptación del ticket de Jira.
- Explica lo hecho en lenguaje simple y breve, y propone el siguiente paso pequeño en vez de entregar un cambio enorme.
- Sugiere dividir un commit cuando pasa de unos 10 archivos o 300 líneas, o mezcla temas.
- Dinero: siempre enteros en centavos (`long`/`Long`), nunca `decimal`, `double` ni `float`. Los nombres terminan en `Cents`. Ver [Arquitectura](./docs/arquitectura/arquitectura.md#dinero).
- Todo dato de negocio lleva `tenant_id`; el tenant sale del token. Nunca confíes en un tenant que llegue por parámetro o cabecera.

## Idioma

- En inglés: identificadores del código, prefijos de commits y ramas, y términos técnicos estándar.
- En español: documentación, descripción de commits, PR, tickets, comentarios del código y textos que ve el usuario.
- Los comentarios del código se escriben para quien lo revisa; no son mensajes al usuario.

## Documentación

Todo `.md` del proyecto (menos el `README.md` de la raíz) sigue la skill `documentar`: fecha de redacción y, debajo, el autor (la persona del equipo, no el agente). El `README.md` de la raíz sigue `readme-portada`.

## Skills y subagentes

La fuente única está en `agentes/`. Las copias de `.claude/` y de otras herramientas se generan y no se editan a mano.
