#!/usr/bin/env python3
"""Genera un SVG por tecnología (icono con el nombre debajo) para la portada de un README.

Uso, desde la raíz del proyecto:
    python3 generar-iconos.py <carpeta-destino> "slug|Nombre|url-del-icono-svg" ...
"""

import base64
import sys
import urllib.request
from html import escape
from pathlib import Path

PLANTILLA = (
    '<svg xmlns="http://www.w3.org/2000/svg" width="{ancho}" height="64" viewBox="0 0 {ancho} 64">'
    '<image href="data:image/svg+xml;base64,{icono}" x="{x}" y="4" width="36" height="36"/>'
    '<text x="{centro}" y="57" text-anchor="middle" '
    'font-family="-apple-system,Segoe UI,Helvetica,Arial,sans-serif" '
    'font-size="12" font-weight="600" fill="#8b949e">{nombre}</text></svg>\n'
)


def main():
    if len(sys.argv) < 3:
        sys.exit(__doc__)
    destino = Path(sys.argv[1])
    destino.mkdir(parents=True, exist_ok=True)
    for entrada in sys.argv[2:]:
        slug, nombre, url = entrada.split('|', 2)
        peticion = urllib.request.Request(url, headers={'User-Agent': 'generar-iconos'})
        crudo = urllib.request.urlopen(peticion, timeout=20).read()
        if b'<svg' not in crudo:
            sys.exit(f'No es un SVG: {url}')
        # Ancho según el nombre, con un mínimo que separa los iconos entre sí
        ancho = max(92, len(nombre) * 8 + 16)
        svg = PLANTILLA.format(
            ancho=ancho,
            centro=ancho // 2,
            x=ancho // 2 - 18,
            icono=base64.b64encode(crudo).decode(),
            nombre=escape(nombre),
        )
        (destino / f'{slug}.svg').write_text(svg, encoding='utf-8')
        print(destino / f'{slug}.svg')


if __name__ == '__main__':
    main()
