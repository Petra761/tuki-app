/* Datos de ejemplo y funciones de formato compartidas. Todo se genera en el navegador; no hay backend. */
const MES=['enero','febrero','marzo','abril','mayo','junio','julio','agosto','septiembre','octubre','noviembre','diciembre'];
const DS=['dom','lun','mar','mié','jue','vie','sáb'];
const TODAY=new Date(2026,11,11);

/* Cuentas de ejemplo, agrupadas por categoría. Las de grupo 'personas' son cuentas que representan personas:
   saldo positivo = te debe, negativo = le debes. Solo la moneda oficial de la app: bolivianos (Bs). */
const GRUPOS={efectivo:{l:'Efectivo',i:'wallet'},tarjetas:{l:'Tarjetas',i:'credit-card'},billeteras:{l:'Billeteras digitales',i:'device-mobile'},personas:{l:'Personas',i:'users'}};
const CUENTAS=[{id:1,n:'Efectivo',g:'efectivo',v:45000},{id:9,n:'Ahorro en casa',g:'efectivo',v:120000},{id:2,n:'Débito BNB',g:'tarjetas',v:185000},{id:3,n:'Débito Mercantil',g:'tarjetas',v:234010},{id:4,n:'Crédito BCP',g:'tarjetas',v:-62000},{id:5,n:'Billetera 1',g:'billeteras',v:320040},{id:6,n:'Billetera 2',g:'billeteras',v:406000},{id:7,n:'Carlos',g:'personas',v:30000},{id:8,n:'Ana',g:'personas',v:-15000}];
const SALDO_TOTAL=CUENTAS.reduce((s,x)=>s+x.v,0); /* en centavos. Las personas son cuentas y suman */

/* Categorías de ejemplo: ícono y nombre. g = gasto, i = ingreso */
const CATS={g:[['soup','Comida'],['bus','Transporte'],['bulb','Servicios'],['movie','Ocio'],['home','Casa'],['heart','Salud'],['shopping-bag','Compras'],['dots','Otros']],
            i:[['cash','Sueldo'],['briefcase','Freelance'],['bike','Ventas'],['gift','Regalo'],['dots','Otros']]};

/* Generador pseudoaleatorio con semilla: el mismo mes siempre da los mismos movimientos */
function rng(a){return function(){a|=0;a=a+0x6D2B79F5|0;let t=Math.imul(a^a>>>15,1|a);t=t+Math.imul(t^t>>>7,61|t)^t;return((t^t>>>14)>>>0)/4294967296}}
const GT=[['Mercado','Comida','shopping-cart',4000,24000],['Almuerzo','Comida','soup',2500,6000],['Pasaje','Transporte','bus',300,2000],['Café','Comida','coffee',1200,2500],['Cine','Ocio','movie',3500,8000]];
const redondea=x=>Math.round(x/50)*50;

/* Movimientos de un mes. Los montos son enteros en centavos, como en la app */
function gen(y,m){
  const r=rng(y*12+m+7),n=new Date(y,m+1,0).getDate(),cur=(y===TODAY.getFullYear()&&m===TODAY.getMonth()),last=cur?TODAY.getDate():n,fl=4+((y*12+m)%8),out=[];
  for(let d=1;d<=last;d++){
    if(d===1)out.push({d,n:'Sueldo',c:'Sueldo',i:'cash',t:'i',v:465000});
    if(d===3)out.push({d,n:'Internet',c:'Servicios',i:'wifi',t:'g',v:18000});
    if(d===8)out.push({d,n:'Luz',c:'Servicios',i:'bulb',t:'g',v:redondea(9000+r()*5000)});
    if(d===9)out.push({d,n:'Venta de bicicleta',c:'Ventas',i:'bike',t:'i',v:25000});
    if(d===fl)out.push({d,n:'Proyecto freelance',c:'Freelance',i:'briefcase',t:'i',v:redondea(40000+r()*80000)});
    if(r()<.6){const g=GT[Math.floor(r()*GT.length)];out.push({d,n:g[0],c:g[1],i:g[2],t:'g',v:redondea(g[3]+r()*(g[4]-g[3]))})}
    if(r()<.25){const g=GT[Math.floor(r()*GT.length)];out.push({d,n:g[0],c:g[1],i:g[2],t:'g',v:redondea(g[3]+r()*(g[4]-g[3]))})}
  }
  const ra=rng(y*12+m+99),prop=['Efectivo','Débito BNB','Débito Mercantil','Crédito BCP','Billetera 1','Billetera 2','Ahorro en casa'];
  out.forEach(x=>{ /* cuenta a la que se cargó cada movimiento (dato de ejemplo) */
    if(x.n==='Sueldo')x.a='Débito BNB';
    else if(x.n==='Venta de bicicleta')x.a='Carlos';
    else if(x.n==='Internet'||x.n==='Luz')x.a='Débito Mercantil';
    else if(x.n==='Proyecto freelance')x.a='Billetera 1';
    else if(x.t==='g'&&x.c==='Comida'&&x.d%5===0)x.a='Ana';
    else x.a=prop[Math.floor(ra()*prop.length)];
  });
  out.forEach((x,k)=>{x.id=y+'-'+m+'-'+k});
  return out;
}
/* Busca un movimiento de ejemplo por su identificador */
function movimiento(id){const[y,m]=String(id).split('-').map(Number);const x=Number.isInteger(y)&&Number.isInteger(m)?gen(y,m).find(v=>v.id===id):null;return x?{...x,y,m}:null}
const tot=a=>{const i=a.filter(x=>x.t==='i').reduce((s,x)=>s+x.v,0),g=a.filter(x=>x.t==='g').reduce((s,x)=>s+x.v,0);return{i,g,b:i-g}};

/* Formato de dinero: Bs 4.486,25. Signo + o − (U+2212) siempre visible */
function fmt(c){const a=Math.abs(c),e=Math.floor(a/100),f=String(a%100).padStart(2,'0');return 'Bs '+String(e).replace(/\B(?=(\d{3})+(?!\d))/g,'.')+','+f}
const sg=(t,v)=>(t==='i'?'+ ':'− ')+fmt(v);
const sn=v=>(v>=0?'+ ':'− ')+fmt(v);

/* Gasto grande (desde Bs 150) e ingreso en peso 600; gasto chico en 400. Umbral provisional */
function row(x,first){
  const c=x.t==='i'?'inc':(x.v>=15000?'eb':'es'),w=(x.t==='i'||x.v>=15000)?600:400;
  const et=x.id?'a':'div';
  return `<${et} class="r${first?' f':''}"${x.id?` href="movimiento.html?id=${x.id}"`:''}><div class="ic" style="background:color-mix(in srgb,var(--${c}) 14%,transparent);color:var(--${c})"><i class="ti ti-${x.i}" aria-hidden="true"></i></div><div style="flex:1;min-width:0;overflow-wrap:anywhere"><div style="font-size:14px">${x.n}</div><div class="s">${x.c}</div></div><div style="font-size:14px;font-weight:${w};color:var(--${c})">${sg(x.t,x.v)}</div></${et}>`;
}
function dayLabel(y,m,d,low){
  const dt=new Date(y,m,d),df=Math.round((TODAY-dt)/864e5);
  if(df===0)return low?'hoy':'Hoy';
  if(df===1)return low?'ayer':'Ayer';
  return DS[dt.getDay()]+' '+d+' '+MES[m].slice(0,3);
}
