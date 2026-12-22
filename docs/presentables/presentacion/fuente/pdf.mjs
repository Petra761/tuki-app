// Copia de respaldo: cada paso, ya terminado, es una página.
// Uso: node pdf.mjs <carpeta de un proyecto con playwright instalado>
import { createRequire } from 'node:module';
import { readFileSync } from 'node:fs';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const aqui = dirname(fileURLToPath(import.meta.url));
const { archivo } = JSON.parse(readFileSync(join(aqui, 'app.json'), 'utf8'));
const { chromium } = createRequire(join(resolve(process.argv[2] ?? '.'), '/'))('playwright');
const navegador = await chromium.launch();
const pagina = await navegador.newPage({ viewport: { width: 1920, height: 1080 }, deviceScaleFactor: 1.5, reducedMotion: 'reduce' });
await pagina.goto(`file://${join(aqui, `../${archivo}.html`)}`);
const total = await pagina.evaluate(() => recorrido.length);
const fotos = [];
for (let i = 0; i < total; i++) {
    await pagina.evaluate((n) => irA(n), i);
    await pagina.waitForTimeout(150);
    fotos.push((await pagina.screenshot({ type: 'jpeg', quality: 93 })).toString('base64'));
}
await pagina.setContent(`<style>@page{size:1920px 1080px;margin:0}body{margin:0}img{display:block;width:1920px;height:1080px;break-after:page}img:last-child{break-after:auto}</style>${fotos.map((f) => `<img src="data:image/jpeg;base64,${f}">`).join('')}`);
await pagina.pdf({ path: join(aqui, `../${archivo}.pdf`), width: '1920px', height: '1080px', printBackground: true });
await navegador.close();
console.log(`Listo: ${archivo}.pdf,`, total, 'páginas');
