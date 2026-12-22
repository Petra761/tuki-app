#!/usr/bin/env bash
# Muestra el celular en la laptop por USB, con los toques visibles.
# Después, en la presentación, pulsar C y elegir la ventana "{{nombre}}".
# Uso: proyectar.sh            solo proyecta
#      proyectar.sh grabar     proyecta y graba el video de respaldo
set -euo pipefail

carpeta="$(cd "$(dirname "$0")" && pwd)"

if ! adb get-state >/dev/null 2>&1; then
    echo "No veo el celular. Revisa el cable y acepta 'Permitir depuración USB'."
    exit 1
fi

opciones=(--show-touches --stay-awake --no-audio --disable-screensaver --window-borderless --window-title="{{nombre}}")
if [[ "${1:-}" == "grabar" ]]; then
    opciones+=(--record="$carpeta/respaldo-$(date +%H%M%S).mp4")
fi

exec scrcpy "${opciones[@]}"
