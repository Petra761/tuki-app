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

## Colores y componentes

Las decisiones tomadas durante estas pantallas ya están en el [DESIGN.md](../../../android/DESIGN.md), que se actualizó en la rama `docs/TK-38-design-md`.

## Pendientes generales

- **Íconos:** hay que elegir el conjunto. La recomendación es Material Symbols, pero faltan por confirmar en fuentes oficiales su licencia y si `material-icons-extended` está en desuso. Las maquetas usaron Tabler solo para ilustrar.
- **Deslizar para cambiar de mes y otros gestos:** sin diseño.
- **Estados vacío, cargando y error:** el patrón está en [Carga y error](./estados.md); falta revisar cada pantalla con él.
