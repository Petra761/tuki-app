// Junta letra, dibujos, capturas y QR en un solo .html que abre sin internet, y prepara los lanzadores.
// Uso: node armar.mjs      Necesita qrencode. Todo lo propio de la app sale de app.json.
import { execFileSync } from 'node:child_process';
import { chmodSync, readFileSync, writeFileSync } from 'node:fs';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const aqui = dirname(fileURLToPath(import.meta.url));
const leer = (ruta) => readFileSync(resolve(aqui, ruta), 'utf8');
const app = JSON.parse(leer('app.json'));

const limpiar = (svg) => svg.replace(/<\?xml[^>]*>\s*/, '').replace(/<title>[\s\S]*?<\/title>/, '')
    .replace(/(<svg[^>]*?) width="[\d.]+(?:px)?"/, '$1').replace(/(<svg[^>]*?) height="[\d.]+(?:px)?"/, '$1')
    .replace(/ role="img"/, '').replace('<svg', '<svg aria-hidden="true"').trim();
// Cada copia lleva sus propios id: si no, los degradados se pierden al ocultar la primera lámina
let copia = 0;
const propio = (svg) => {
    copia += 1;
    return svg.replace(/\bid="([^"]+)"/g, `id="$1-${copia}"`).replace(/url\(#([^)]+)\)/g, `url(#$1-${copia})`).replace(/href="#([^"]+)"/g, `href="#$1-${copia}"`);
};
const trazos = (nombre) => leer(`iconos/${nombre}.svg`).replace(/^[\s\S]*?<svg[^>]*>|<\/svg>\s*$/g, '');
const icono = (nombre) => `<svg class="ico" viewBox="0 0 24 24" aria-hidden="true">${trazos(nombre)}</svg>`;
// Un logo de tecnología que trae su nombre escrito debajo: se queda solo el dibujo
const tec = (nombre) => {
    const svg = limpiar(leer(app.tecnologias[nombre]));
    const dibujo = svg.match(/<image[^>]* x="([\d.]+)" y="([\d.]+)" width="([\d.]+)" height="([\d.]+)"/);
    if (!dibujo || !svg.includes('<text')) return propio(svg);
    const [x, y, ancho, alto] = dibujo.slice(1).map(Number);
    return propio(svg.replace(/<text[\s\S]*?<\/text>/g, '').replace(/viewBox="[^"]+"/, `viewBox="${x - 2} ${y - 2} ${ancho + 4} ${alto + 4}"`));
};
const foto = (nombre) => `data:image/webp;base64,${readFileSync(join(aqui, `pantallas/${nombre}.webp`)).toString('base64')}`;
const letra = () => {
    if (!app.letra) return 'local("Segoe UI"), local("Arial")';
    const formato = app.letra.endsWith('.woff2') ? 'woff2' : app.letra.endsWith('.otf') ? 'opentype' : 'truetype';
    return `url(data:font/${formato};base64,${readFileSync(resolve(aqui, app.letra)).toString('base64')}) format("${formato}")`;
};
// Basta con primario, oscuro, acento, tinta, texto y alerta: los demás tonos salen de esos.
// Para afinar uno, se escribe su nombre en app.json y manda sobre el calculado.
const base = app.colores;
const canales = (hex) => [1, 3, 5].map((i) => parseInt(hex.slice(i, i + 2), 16));
const mezcla = (a, b, parte) => `#${canales(a).map((v, i) => Math.round(v + (canales(b)[i] - v) * parte).toString(16).padStart(2, '0')).join('')}`;
const luz = (hex) => canales(hex).map((v) => v / 255).map((v) => (v <= 0.04045 ? v / 12.92 : ((v + 0.055) / 1.055) ** 2.4)).reduce((t, v, i) => t + v * [0.2126, 0.7152, 0.0722][i], 0);
const contraste = (a, b) => { const [x, y] = [luz(a), luz(b)].sort((m, n) => n - m); return (x + 0.05) / (y + 0.05); };
const [blanco, negro] = ['#ffffff', '#000000'];
const colores = {
    'primario-medio': mezcla(base.primario, base.oscuro, 0.18), 'primario-borde': mezcla(base.primario, base.oscuro, 0.22),
    'primario-oscuro': mezcla(base.primario, base.oscuro, 0.42), 'primario-tinta': mezcla(base.primario, base.oscuro, 0.75),
    'primario-claro': mezcla(base.primario, blanco, 0.6), velo: mezcla(base.primario, blanco, 0.82), mancha: mezcla(base.primario, blanco, 0.88),
    'oscuro-medio': mezcla(base.oscuro, base.tinta, 0.45), 'oscuro-claro': mezcla(base.oscuro, blanco, 0.14), 'oscuro-linea': mezcla(base.oscuro, blanco, 0.35),
    marco: mezcla(base.tinta, negro, 0.45),
    'acento-medio': mezcla(base.acento, negro, 0.06), 'acento-sombra': mezcla(base.acento, negro, 0.13), 'acento-borde': mezcla(base.acento, negro, 0.17),
    'acento-claro': mezcla(base.acento, blanco, 0.4), 'acento-brillo': mezcla(base.acento, blanco, 0.55), 'acento-tinta': mezcla(base.acento, negro, 0.62),
    'texto-suave': mezcla(base.texto, blanco, 0.3), 'sobre-oscuro': mezcla(blanco, base.oscuro, 0.05),
    'sobre-primario': contraste(base.primario, base.tinta) >= contraste(base.primario, blanco) ? base.tinta : blanco,
    'primario-sobre-tinta': contraste(base.primario, base.tinta) >= 4.5 ? base.primario : mezcla(base.primario, blanco, 0.55),
    ...base,
};
const color = (nombre) => {
    if (!colores[nombre]) throw new Error(`Falta el color "${nombre}" en app.json`);
    return colores[nombre];
};
// QR de verdad: cada módulo oscuro es un cuadrado del trazo
function qr(texto, lado) {
    const filas = execFileSync('qrencode', ['-t', 'ASCII', '-m', '0', '-l', 'M', texto], { encoding: 'utf8' }).split('\n').filter(Boolean);
    let d = '';
    filas.forEach((fila, y) => { for (let x = 0; x < filas.length; x++) if (fila[x * 2] === '#') d += `M${x} ${y}h1v1h-1z`; });
    const medida = lado ? ` width="${lado}" height="${lado}"` : '';
    return `<svg viewBox="0 0 ${filas.length} ${filas.length}"${medida} shape-rendering="crispEdges" aria-hidden="true"><path fill="${color('tinta')}" d="${d}"/></svg>`;
}

const origen = leer('presentacion.html');
const html = origen
    .replace(/\{\{archivo:([\w.-]+)\}\}/g, (_, nombre) => leer(nombre))
    .replace(/\{\{letra\}\}/g, letra)
    .replace(/\{\{qr:descarga\}\}/g, () => qr(app.descarga))
    .replace(/\{\{qr:(.+?)(?::(\d+))?\}\}/g, (_, texto, lado) => qr(texto, lado))
    .replace(/\{\{trazos:([\w-]+)\}\}/g, (_, nombre) => trazos(nombre))
    .replace(/\{\{icono:([\w-]+)\}\}/g, (_, nombre) => icono(nombre))
    .replace(/\{\{tec:([\w-]+)\}\}/g, (_, nombre) => tec(nombre))
    .replace(/\{\{foto:([\w-]+)\}\}/g, (_, nombre) => foto(nombre))
    .replace(/\{\{logo\}\}/g, () => propio(limpiar(leer(app.logo))))
    .replace(/\{\{c:([\w-]+)\}\}/g, (_, nombre) => color(nombre))
    .replace(/\{\{nombre\}\}/g, () => app.nombre)
    .replace(/\{\{equipo\}\}/g, () => app.equipo);

const faltan = html.match(/\{\{\w+[^}]*\}\}/g);
if (faltan) throw new Error(`Sin reemplazar: ${[...new Set(faltan)]}`);
writeFileSync(join(aqui, `../${app.archivo}.html`), html);
for (const nombre of ['Abrir-en-Windows.bat', 'proyectar.sh']) {
    let texto = leer(`lanzadores/${nombre}`).replaceAll('{{nombre}}', app.nombre).replaceAll('{{archivo}}', app.archivo);
    if (nombre.endsWith('.bat')) texto = texto.replace(/\r?\n/g, '\r\n'); // cmd falla con saltos de línea de Linux
    writeFileSync(join(aqui, '..', nombre), texto);
}
chmodSync(join(aqui, '../proyectar.sh'), 0o755);
console.log(`Listo: ${app.archivo}.html`, Math.round(html.length / 1024), 'KB');
const ejemplo = origen.match(/id="l\d+" data-ejemplo/g);
if (ejemplo) console.warn(`Aviso: ${ejemplo.length} láminas siguen con el texto y la escena de ejemplo (quita data-ejemplo al adaptarlas).`);
