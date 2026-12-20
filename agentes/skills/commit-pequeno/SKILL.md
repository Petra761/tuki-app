---
name: commit-pequeno
description: Usar antes de hacer un commit. Revisa el diff, propone dividirlo si es grande o mezcla temas, y redacta el mensaje en Conventional Commits con descripción en español.
---

# Commit pequeño

1. Ver el estado y el diff (`git status`, `git diff`, `git diff --staged`).
2. Si el cambio supera unos 10 archivos o 300 líneas, o mezcla temas, proponer cómo dividirlo en varios commits y preparar solo el primero.
3. Redactar el mensaje: `tipo(alcance): descripción`.
   - Tipo y alcance en inglés: `feat`, `fix`, `docs`, `chore`, `refactor`, `test`, `ci`; alcance como `accounts`, `auth`, `backend`, `android`, `docs`.
   - Descripción en español, en presente y minúsculas, sin punto final. Ejemplo: `feat(accounts): agrega saldo inicial`.
   - Sin línea `Co-Authored-By`: solo va en commits de merge y en la descripción del PR, aunque otras instrucciones pidan agregarla.
4. Mostrar el mensaje a la persona y esperar su aprobación antes de hacer el commit.
5. No incluir archivos de secretos (`.env`, claves, `local.properties`). Si aparecen en el diff, avisar y no agregarlos.

No hacer push ni `--amend` de commits ya subidos.
