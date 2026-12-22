// Fotografía cada paso y prueba el celular flotante, todo en paralelo (menos de un minuto).
// Uso: node revisar.mjs <carpeta de un proyecto con playwright> <carpeta de salida>
import { createRequire } from 'node:module';
import { mkdirSync, readFileSync } from 'node:fs';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const aqui = dirname(fileURLToPath(import.meta.url));
const salida = resolve(process.argv[3] ?? 'revision');
mkdirSync(salida, { recursive: true });
const pw = createRequire(join(resolve(process.argv[2] ?? '.'), '/'))('playwright');
const { archivo } = JSON.parse(readFileSync(join(aqui, 'app.json'), 'utf8'));
const url = `file://${join(aqui, `../${archivo}.html`)}`;
const errores = [];
const vigilar = (pagina, donde) => {
    pagina.on('pageerror', (e) => errores.push(`${donde}: ${e.message}`));
    pagina.on('console', (m) => m.type() === 'error' && errores.push(`${donde}: ${m.text()}`));
};

async function fotos(motor, ancho, alto, reducido) {
    const nombre = `${motor}-${ancho}${reducido ? '-quieto' : ''}`;
    const navegador = await pw[motor].launch();
    const contexto = await navegador.newContext({ viewport: { width: ancho, height: alto }, reducedMotion: reducido ? 'reduce' : 'no-preference' });
    const primera = await contexto.newPage();
    await primera.goto(url);
    const total = await primera.evaluate(() => recorrido.length);
    const listas = await Promise.all(Array.from({ length: total }, async (_, i) => {
        const pagina = await contexto.newPage();
        vigilar(pagina, `${nombre} paso ${i + 1}`);
        // Entra por el paso anterior para ver también cómo termina el cambio
        await pagina.goto(`${url}#${Math.max(1, i)}`);
        await pagina.waitForTimeout(400);
        if (i > 0) await pagina.keyboard.press('ArrowRight');
        await pagina.waitForTimeout(reducido ? 300 : 3000);
        const foto = await pagina.screenshot({ path: join(salida, `${nombre}-${i + 1}.png`) });
        return `<img src="data:image/png;base64,${foto.toString('base64')}">`;
    }));
    await primera.setViewportSize({ width: 1600, height: 900 });
    await primera.setContent(`<style>body{margin:0;background:#888;display:grid;grid-template-columns:1fr 1fr;gap:8px}img{width:100%;display:block}</style>${listas.join('')}`);
    await primera.screenshot({ path: join(salida, `hoja-${nombre}.png`), fullPage: true });
    await navegador.close();
    return `${nombre}: ${total} pasos`;
}

async function celular() {
    const navegador = await pw.chromium.launch({ args: ['--use-fake-ui-for-media-stream', '--use-fake-device-for-media-stream'] });
    const p = await navegador.newPage({ viewport: { width: 1366, height: 768 } });
    vigilar(p, 'celular');
    const estado = () => p.evaluate(() => ({ conectado: raiz.classList.contains('conectado'), foco: raiz.classList.contains('foco'), x: celular.offsetLeft, paso: actual }));
    const exigir = (cosa, texto) => { if (!cosa) errores.push(`celular: ${texto}`); };
    await p.goto(url);
    await p.keyboard.press('c'); await p.waitForTimeout(1500);
    const a = await estado(); exigir(a.conectado, 'no conecta');
    const caja = await p.locator('#asa').boundingBox();
    await p.mouse.move(caja.x + 80, caja.y + 200); await p.mouse.down(); await p.mouse.move(caja.x - 320, caja.y + 220, { steps: 6 }); await p.mouse.up();
    const b = await estado(); exigir(Math.abs(a.x - b.x - 400) < 3, 'no se arrastra');
    await p.keyboard.press('f'); await p.waitForTimeout(700); exigir((await estado()).foco, 'no entra en focus');
    await p.keyboard.press('Escape'); await p.waitForTimeout(700); const c = await estado(); exigir(!c.foco && Math.abs(c.x - b.x) < 3, 'no vuelve a su lugar');
    await p.keyboard.press('ArrowRight'); exigir((await estado()).paso === 1, 'las flechas dejan de pasar láminas');
    await navegador.close();
    return 'celular: conectar, arrastrar, focus y volver';
}

const hechas = await Promise.all([fotos('chromium', 1920, 1080), fotos('firefox', 1366, 768), fotos('webkit', 1920, 1080), fotos('chromium', 1366, 768, true), celular()]);
console.log(hechas.join('\n'));
console.log(errores.length ? `ERRORES:\n${errores.join('\n')}` : 'Sin errores');
console.log('Mira las hojas de', salida);
process.exitCode = errores.length ? 1 : 0;
