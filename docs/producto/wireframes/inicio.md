# Pantalla Inicio

Fecha de redacción: 11-12-2026

Autor: Herberth

Wireframe de la pantalla Inicio de la app Android: balance, ingresos y gastos, gráfica de pastel y últimos movimientos. La barra inferior y el botón `+` están en [Navegación principal](./navegacion.md).

## Estructura, de arriba hacia abajo

1. **Cabecera.** Saludo ("Hola, Herberth"), título Inicio y avatar con la inicial (fondo lima, letra oscura).
2. **Tarjeta de balance.** Es la única tarjeta de la pantalla; el resto va directo sobre el fondo.
   - Balance total de las cuentas que la persona incluye, en grande y sin signo.
   - Ganancia del mes, en el color de ganancia.
   - Ingresos y gastos totales, lado a lado y separados por una línea fina, dentro de la misma tarjeta.
3. **Selector Gastos | Ingresos.** Control de ancho completo con una pieza que se desliza. Cada opción lleva una flecha: roja hacia abajo para gastos, verde hacia arriba para ingresos.
4. **Gráfica de pastel.**
   - Las categorías se ordenan de mayor a menor. La mayor lleva el tono más intenso y las demás bajan de intensidad.
   - En el centro: porcentaje y nombre de la categoría mayor.
   - A un lado, la leyenda con el nombre y el porcentaje de cada categoría.
   - Separador de unos 3 px entre porciones.
5. **Gastado del ingreso.** Barra de progreso con el porcentaje del ingreso que ya se gastó.
6. **Últimos movimientos.** Título, el enlace "Ver todos" (abre [Movimientos](./movimientos.md)) y entre cinco y seis filas, sin caja alrededor.

## Fila de movimiento

- Ícono de la categoría en un cuadrado redondeado con un tinte suave del color del monto.
- Nombre del movimiento y, debajo, la categoría y la fecha relativa ("hoy", "ayer").
- Monto a la derecha con signo `+` o `−`. Ingreso y gasto grande en peso 600; gasto chico en peso 400.

## Datos

| Elemento | Origen |
| -------- | ------ |
| Balance total | Suma de los saldos de las cuentas activas incluidas en el total |
| Ingresos y gastos | Totales del mes actual, entre todas las cuentas |
| Pastel | Movimientos del mes por categoría, según el selector |
| Gastado del ingreso | Gastos del mes entre ingresos del mes |

Los montos se guardan en centavos y se muestran como `Bs 4.486,25`. Ver [Dinero en pantalla](../../../android/DESIGN.md#dinero-en-pantalla).

## Comportamiento

- Al cambiar el selector, el pastel y la leyenda cambian. La animación de entrada del pastel y del saldo está propuesta en el [DESIGN.md](../../../android/DESIGN.md#animaciones-de-tuki).
- La barra inferior pasa de burbuja a fundida con el borde al llegar al final del scroll.

## Estilo

- Una sola capa visual: se evitan las cajas sobre cajas.
- Formas redondeadas: tarjeta de balance con esquinas de 28, íconos en cuadrados redondeados y leyendas con punto redondo.
- La tarjeta de balance usa un lima muy pálido en tema claro y el verde oscuro `#24473A` en tema oscuro.
- Gama del pastel de ingresos: verdes, del más intenso al más claro. **Es una propuesta nueva**: el `DESIGN.md` solo define la escala de gastos y sus contrastes no se midieron.

## Pendientes

- Confirmar si "ingresos y gastos totales" son los del mes (como en la maqueta) o los históricos.
- La leyenda del pastel debería mostrar también el monto, como pide el `DESIGN.md`. En la maqueta solo hay porcentaje por falta de espacio.
- Estados sin definir: cuenta nueva sin movimientos, cargando, error de red y balance negativo.
- Qué ocurre al tocar una categoría del pastel. Idea: abrir sus movimientos.
- Cantidad exacta de movimientos recientes (cinco o seis).
