/*
  Marco del celular compartido: cabecera de la página, tema claro y oscuro,
  barra inferior, botón flotante, hoja de registro y scroll de la barra.
  Cada pantalla lo usa así:
    Tuki.montar({titulo, pantalla, fab, contenido(dark), clic(elemento)})
  - contenido(dark) devuelve el HTML de la pantalla para el tema claro (false) u oscuro (true).
  - clic(elemento) devuelve true si el clic cambió el estado de la pantalla.
    - barra: false oculta la barra inferior (formularios a pantalla completa).
*/
const Tuki=(function(){
  const NAV=[['inicio','home','Inicio'],['movimientos','list','Movim.'],['cuentas','wallet','Cuentas'],['mas','dots','Más']];
  let cfg,root,tema='ambos',hoja=false;
  try{tema=localStorage.getItem('tuki-tema')||'ambos'}catch(e){}

  function cabecera(){
    document.body.insertAdjacentHTML('afterbegin',`<div class="top"><a class="vol" href="index.html">← Índice de pantallas</a><h1>Prototipo visual de Tuki · ${cfg.titulo}</h1>
      <p>Referencia visual de la app Android: no es el código de la app. Los datos son de ejemplo.</p>
      <div class="tg" role="group" aria-label="Tema">${[['ambos','Ambos'],['claro','Claro'],['oscuro','Oscuro']].map(([k,l])=>`<button data-th="${k}" class="${tema===k?'on':''}">${l}</button>`).join('')}</div></div>`);
    document.querySelector('.tg').addEventListener('click',e=>{
      const b=e.target.closest('[data-th]');if(!b)return;
      tema=b.dataset.th;try{localStorage.setItem('tuki-tema',tema)}catch(x){}
      document.querySelectorAll('.tg button').forEach(x=>x.classList.toggle('on',x===b));monta();
    });
  }
  /* La barra se funde con el borde solo al llegar al final de una pantalla que se desplaza */
  function dock(sc){sc.parentElement.classList.toggle('dk',sc.scrollHeight>sc.clientHeight&&sc.scrollTop+sc.clientHeight>=sc.scrollHeight-6)}
  function monta(){
    const modos=tema==='ambos'?[['','Tema claro'],['d','Tema oscuro']]:tema==='claro'?[['','Tema claro']]:[['d','Tema oscuro']];
    root.innerHTML=modos.map(([c,l])=>`<div><div class="p ${c}"><div class="vp"><div class="sc"></div><button class="fab" data-sheet="1" aria-label="Registrar movimiento"><i class="ti ti-plus" aria-hidden="true"></i></button><nav class="nav" aria-label="Navegación principal"></nav><div class="sheet"></div></div></div><div class="cap">${l}</div></div>`).join('');
    root.querySelectorAll('.sc').forEach(sc=>sc.addEventListener('scroll',()=>dock(sc)));
    pinta(true);
  }
  function pinta(reset){
    root.querySelectorAll('.p').forEach(p=>{
      const dark=p.classList.contains('d'),sc=p.querySelector('.sc'),t=sc.scrollTop;
      sc.classList.toggle('cf',!!cfg.fab);sc.innerHTML=cfg.contenido(dark);sc.scrollTop=reset?0:t;dock(sc);
      p.querySelector('.nav').innerHTML=NAV.map(([k,i,l])=>`<a class="n ${cfg.pantalla===k?'a':''}" href="${k}.html" ${cfg.pantalla===k?'aria-current="page"':''}><b><i class="ti ti-${i}" aria-hidden="true"></i></b>${l}</a>`).join('');
      p.querySelector('.fab').hidden=!cfg.fab;p.querySelector('.nav').hidden=cfg.barra===false;
      const sh=p.querySelector('.sheet');sh.classList.toggle('on',hoja);
      sh.innerHTML=`<div class="pn" role="dialog" aria-label="Registrar movimiento"><div class="hn"></div><div style="font-size:16px;font-weight:600;margin-bottom:8px">Registrar</div>
       <a class="op" href="movimiento-nuevo.html?tipo=gasto"><div class="ic" style="background:color-mix(in srgb,var(--eb) 14%,transparent);color:var(--eb)"><i class="ti ti-arrow-down-right" aria-hidden="true"></i></div>Gasto</a>
       <a class="op" href="movimiento-nuevo.html?tipo=ingreso"><div class="ic" style="background:color-mix(in srgb,var(--inc) 14%,transparent);color:var(--inc)"><i class="ti ti-arrow-up-right" aria-hidden="true"></i></div>Ingreso</a>
       <button class="op" data-sheet="0" style="color:var(--t2);justify-content:center;font-size:14px">Cancelar</button></div>`;
    });
  }
  function montar(c){
    cfg=c;root=document.getElementById('root');cabecera();monta();
    root.addEventListener('click',e=>{
      const t=e.target,b=t.closest('[data-sheet]');
      if(b&&!t.classList.contains('sheet')){hoja=b.dataset.sheet==='1';pinta(false);return}
      if(t.classList.contains('sheet')){hoja=false;pinta(false);return}
      if(cfg.clic&&cfg.clic(t))pinta(false);
    });
  }
  return{montar,pinta};
})();
