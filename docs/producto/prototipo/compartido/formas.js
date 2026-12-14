/* Ayudas de las pantallas secundarias: diálogo de confirmación, foco y texto seguro */
const esc=t=>String(t).replace(/[&<>"]/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;'}[c]));
/* acciones es el HTML de los botones; el que cierra el diálogo lleva data-cerrar="1" */
const dialogo=(titulo,texto,acciones)=>`<div class="dlg"><div role="alertdialog" aria-modal="true" aria-label="${esc(titulo)}"><h2>${esc(titulo)}</h2><p>${esc(texto)}</p><div class="acc">${acciones}</div></div></div>`;
/* El marco redibuja después del clic: el foco se pone luego, en el mismo teléfono */
function enfocar(origen,selector){
  const i=[...document.querySelectorAll('.p')].indexOf(origen.closest('.p'));
  queueMicrotask(()=>document.querySelectorAll('.p')[i]?.querySelector(selector)?.focus({preventScroll:true}));
}
/* Con un diálogo abierto: Escape lo cierra como su botón de cancelar y Tab no sale de él */
document.addEventListener('keydown',e=>{
  const d=e.target.closest?.('.p')?.querySelector('.dlg')||document.querySelector('.dlg');
  if(!d)return;
  if(e.key==='Escape')d.querySelector('[data-cerrar]')?.click();
  if(e.key==='Tab'){
    const f=[...d.querySelectorAll('button,a')],i=f.indexOf(e.target);
    e.preventDefault();f[(i+(e.shiftKey?-1:1)+f.length)%f.length].focus();
  }
});
