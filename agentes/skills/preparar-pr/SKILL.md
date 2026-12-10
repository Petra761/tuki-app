---
name: preparar-pr
description: Usar cuando el trabajo de un ticket está listo para revisión. Corre la verificación, revisa los criterios de aceptación y redacta la descripción del pull request.
---

# Preparar el pull request

1. Correr `./gradlew verificar` (en Windows, `gradlew verificar`) desde la raíz. Si falla, corregir antes de seguir y mostrar el resultado real.
2. Releer los criterios de aceptación del ticket y comprobar uno por uno que se cumplen. Decir cuáles no se pudieron comprobar.
3. Revisar el diff completo contra la rama `develop`. Si pasa de unas 400 líneas, sugerir dividir el trabajo.
4. Redactar la descripción del PR en español: qué cambia, por qué, cómo se probó y el ticket enlazado (`TK-N`).
5. Título en Conventional Commits con alcance, igual que un commit (`feat(accounts): agrega saldo inicial`).
6. Entregar el texto a la persona. El push y la creación del PR los hace la persona después de revisar el diff.

Nunca hacer push, abrir el PR ni fusionar por cuenta propia.
