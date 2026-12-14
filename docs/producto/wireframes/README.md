# Wireframes

Fecha de redacción: 11-12-2026

Autor: Herberth

Wireframes de la app Android de Tuki, en trabajo bajo el ticket TK-37. Cada pantalla se describe en texto: estructura, datos, comportamiento y pendientes. Los colores, la tipografía y el movimiento salen del [DESIGN.md](../../../android/DESIGN.md).

> **Estado: borrador.** Las pantallas se decidieron con maquetas HTML interactivas, en tema claro y oscuro. Para verlas, abre el [prototipo visual](../prototipo/README.md) en un navegador: es una referencia visual, no el código de la app.

## Contenido

- [Navegación principal](./navegacion.md): barra inferior y botón de registro.
- [Pantalla Inicio](./inicio.md): balance, pastel y últimos movimientos.
- [Pantalla Movimientos](./movimientos.md): lista y calendario por mes.
- [Pantalla Cuentas](./cuentas.md): balance y cuentas por categoría.
- [Formulario de nueva cuenta](./nueva-cuenta.md): categoría, nombre y saldo inicial.
- [Pantalla Más](./mas.md): perfil, opciones en cuadrícula y cierre de sesión.
- [Bienvenida y acceso con correo](./acceso.md): Google, GitHub, correo y registro.
- [Registrar un gasto o un ingreso](./movimiento-nuevo.md): monto, cuenta, categoría, fecha y nota.
- [Categorías](./categorias.md): lista, creación, edición y eliminación.
- [Detalle y edición de un movimiento](./movimiento.md): ver, editar y eliminar.
- [Carga y error](./estados.md): esperas, fallos de conexión e indicador giratorio.
- [Prototipo visual](../prototipo/README.md): las pantallas anteriores en HTML, un archivo por pantalla.

## Campos de texto

Un solo estilo en toda la app, de línea simple:

- Sin caja ni fondo: la etiqueta arriba, siempre visible, el texto debajo y una línea.
- En reposo, línea de 1,5 dp en el color del texto secundario.
- Con foco, 3 dp en el color de ingreso. Con error, 3 dp en el color de error y el mensaje debajo.
- El engrosamiento no debe mover el contenido.

## Cambios que el DESIGN.md debe incorporar

Durante el diseño de las pantallas se cambiaron decisiones que el `DESIGN.md` todavía recoge con los valores anteriores:

| Tema | Antes | Ahora |
| ---- | ----- | ----- |
| Claro: fondo | `#F1F4ED` | `#F6F7F3` |
| Claro: texto | `#162420` (verde oscuro) | `#1B1F1D` (casi negro neutro) |
| Claro: tarjeta destacada | `#162420` | `#EAF4CF` (lima muy pálido) con texto `#1B1F1D` |
| Claro: pastilla activa y botón `+` | fondo oscuro, ícono lima | fondo lima `#C7F25A`, ícono `#1B1F1D` |
| Claro: control segmentado | no existía | pista `#E9ECE3`, pieza `#FFFFFF` |
| Oscuro: pastilla activa | lima con ícono oscuro | igual, y el selector usa pista `#1C332E` con pieza `#2C5446` |
| Superficie de tarjetas | no estaba en la tabla de uso | claro `#FFFFFF`, oscuro `#1C332E`, ya definidas en el `DESIGN.md` |
| Gasto sobre la tarjeta destacada | el color de gasto normal | claro `#C4301B`, oscuro `#FF9078`. En oscuro, `#FF6347` sobre `#24473A` da 3,5 y no alcanza 4,5 |
| Barra inferior | cinco secciones | cuatro destinos: Inicio, Movimientos, Cuentas y Más |
| Barra inferior: forma | fija | burbuja flotante que se funde con el borde al final del scroll |

El motivo del cambio en el tema claro es que el verde bosque se sentía como un tema oscuro con el fondo aclarado, y no como un tema claro.

Contrastes medidos de la paleta clara nueva (WCAG 2.x):

| Par | Contraste |
| --- | --------- |
| Texto `#1B1F1D` sobre fondo | 15,5 |
| Texto sobre tarjeta destacada | 14,6 |
| Ingreso `#3C6B14` sobre fondo | 5,9 |
| Ingreso sobre tarjeta destacada | 5,5 |
| Gasto grande `#C4301B` sobre fondo | 5,2 |
| Gasto chico `#B8450F` sobre fondo | 5,0 |
| Texto sobre lima | 12,9 |
| Lima sobre fondo | 1,2 |
| Tarjeta destacada sobre fondo | 1,1 |

Medidos con una auditoría del texto visible de las pantallas del prototipo (todo el texto cumple 4,5 en ambos temas): el rojo oscuro `#FF9078` sobre la tarjeta destacada da 4,67 y el rojo de gasto claro sobre ella da 4,84.

Sin medir todavía: los colores de la gama de ingresos del pastel.

Decisiones que el cambio obliga a revisar:

- La tarjeta destacada pálida casi no se separa del fondo (1,1). Se distingue por forma y tinte, no por contraste.
- El `DESIGN.md` dice que el lima nunca es fondo de tarjeta. El tinte pálido de la tarjeta destacada es una excepción que hay que aceptar o descartar.

## Pendientes generales

- **Íconos:** hay que elegir el conjunto. La recomendación es Material Symbols, pero faltan por confirmar en fuentes oficiales su licencia y si `material-icons-extended` está en desuso. Las maquetas usaron Tabler solo para ilustrar.
- **Deslizar para cambiar de mes y otros gestos:** sin diseño.
- **Estados vacío, cargando y error:** solo está definido el de un mes sin movimientos.
