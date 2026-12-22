# Presentación

Fecha de redacción: 22-12-2026

Autor: Herberth

Diapositivas del Demo Day de Tuki. Son cinco, con animaciones, y muestran el celular en vivo para la demostración.

## Presentar

Descarga esta carpeta y abre `Tuki.html` en Edge o Chrome. Funciona sin internet. Si algo falla, usa `Tuki.pdf`.

| Tecla | Acción |
| ----- | ------ |
| `→` / `←` | Avanzar o volver |
| `C` | Conectar el celular |
| `F` | Modo focus: solo el celular, en grande |
| `P` | Mostrar u ocultar el celular |
| `L` | Cambiar el celular de lado |
| `V` | Sacar el celular a una ventana flotante |
| `M` | Pausar las animaciones |
| `Esc` | Salir del modo focus |

## Mostrar el celular

Necesita [scrcpy](https://github.com/Genymobile/scrcpy) y un Android conectado por USB con la depuración activada.

1. En Windows, haz doble clic en `Abrir-en-Windows.bat`. En Linux, ejecuta `./proyectar.sh` desde esta carpeta.
2. En la presentación, pulsa `C` y elige la ventana "Tuki".
3. No minimices la ventana del celular; puede quedar detrás.

Usa una cuenta de demostración: lo que se ve en el celular se ve en el proyector.

## Editar

`Tuki.html`, `Tuki.pdf`, `Abrir-en-Windows.bat` y `proyectar.sh` se generan; los cambios van en `fuente/`.

| Archivo | Qué contiene |
| ------- | ------------ |
| `app.json` | Nombre, equipo, enlace del QR y colores |
| `presentacion.html` | Textos, estilos, animaciones y teclas |
| `l1.svg`, `l2.svg`, `l4.svg`, `l5.svg` | El dibujo de cada diapositiva |
| `piezas.svg` | El personaje y los objetos |
| `pantallas/` | Capturas de la app, sin la barra de estado |

Desde `docs/presentables/presentacion/fuente`, con Node.js y `qrencode` instalados:

```bash
node armar.mjs
```

El PDF y la revisión en tres navegadores usan Playwright, que no es parte de este repositorio. Pasa la carpeta de un proyecto que lo tenga:

```bash
node pdf.mjs ruta/al/proyecto
```

```bash
node revisar.mjs ruta/al/proyecto ruta/de/salida
```
