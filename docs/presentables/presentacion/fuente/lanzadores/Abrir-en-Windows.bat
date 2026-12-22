@echo off
rem Muestra el celular y abre la presentacion. Doble clic para usar.
cd /d "%~dp0"
where scrcpy >nul 2>nul
if errorlevel 1 (
  echo Falta scrcpy. Instalalo con: winget install --exact Genymobile.scrcpy
  echo Despues cierra esta ventana y vuelve a hacer doble clic.
  pause
  exit /b 1
)
start "" msedge "%~dp0{{archivo}}.html"
echo No cierres esta ventana ni minimices la del celular.
scrcpy --show-touches --stay-awake --no-audio --window-borderless --window-title="{{nombre}}"
if errorlevel 1 (
  echo.
  echo No veo el celular. Revisa el cable y acepta "Permitir depuracion USB" en el celular.
  pause
)
