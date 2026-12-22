# Pantalla Movimientos

Fecha de redacción: 11-12-2026

Autor: Herberth

Wireframe de la pantalla Movimientos de la app Android: los movimientos de un mes, en vista de lista o de calendario, con su resumen. La barra inferior y el botón `+` están en [Navegación principal](./navegacion.md).

## Idea central

Se trabaja por **mes**, no por día, porque un día suele tener muy pocos movimientos. El mes se elige arriba y todo lo demás (resumen, lista y calendario) corresponde a ese mes.

## Estructura, de arriba hacia abajo

1. **Cabecera de una fila.** A la izquierda, el selector de mes: flecha, "Diciembre 2026" con un indicador de menú y flecha. A la derecha, la luz de sincronización y los íconos de buscar y de filtrar (embudo). En pantallas angostas el mes se abrevia ("Dic 2026"). No lleva título grande porque la barra inferior ya indica la sección.
2. **Resumen del mes.** Tarjeta compacta con:
   - Balance del mes, con signo (`+` o `−`).
   - Ingresos y gastos totales del mes.
   - Una nota de comparación con el mes anterior: "Gastos −8 % vs nov".
3. **Controles.** Chips Todos, Gastos e Ingresos a la izquierda y, a la derecha, un conmutador con dos íconos: lista y calendario.
4. **Contenido**, según la vista elegida.

El selector de mes y los controles quedan fijos al hacer scroll. El resumen se va con el desplazamiento para dar más espacio a la lista.

## Buscador

- Se abre desde la lupa y reemplaza la cabecera por un campo de texto.
- Busca por nota o categoría en **todos los meses**, no solo en el que se está viendo. No distingue tildes ni mayúsculas; con varias palabras, tienen que estar todas.
- Los resultados son una lista por día, sin resumen ni calendario, y respetan los filtros puestos.
- La flecha o "atrás" cierran el buscador y vuelven al mes.

## Vista de lista

- Movimientos agrupados por día, del más reciente al más antiguo.
- Cada grupo lleva su encabezado ("Hoy", "Ayer", "mié 9 dic") y, a la derecha, el neto del día.
- Las filas son las mismas que en [Inicio](./inicio.md#fila-de-movimiento).

## Vista de calendario

- Cuadrícula del mes con la semana empezando en lunes (suposición, a confirmar).
- Cada día lleva un punto rojo si hubo gastos y un punto verde si hubo ingresos.
- El día seleccionado se marca con una pastilla lima; hoy lleva un aro.
- Los días futuros no se pueden tocar.
- El filtro de tipo (Todos, Gastos, Ingresos) también cambia los puntos.
- Debajo del calendario van los movimientos del día seleccionado, con su neto. Por defecto, el día de hoy o, en un mes pasado, el último día.

## Filtros por cuenta y categoría

El embudo abre una hoja con las cuentas (una o todas) y las categorías (varias). Se aplican al tocarlas; "Quitar filtros" las limpia. Con filtros puestos, el embudo se ve en lima.

- Cada filtro aparece debajo de los controles como un chip con una `x` para quitarlo.
- El resumen del mes se calcula solo con lo filtrado y su título lo dice: "Balance de Efectivo · Comida". El filtro de tipo no cambia el resumen.
- Si ningún movimiento del mes coincide, se ve "Nada que mostrar con este filtro".

## Filtro por cuenta

Desde [Cuentas](./cuentas.md) se llega a esta pantalla con una cuenta ya filtrada.

- Debajo de los controles aparece un chip con el nombre de la cuenta y una `x` para quitar el filtro.
- El resumen del mes (balance, ingresos y gastos) pasa a ser el de esa cuenta, y su título dice "Balance de" seguido del nombre.
- La lista y el calendario muestran solo los movimientos de esa cuenta.
- Si la cuenta no tuvo movimientos en el mes, se ve el estado vacío del mes.

## Selector de mes

- Las flechas cambian de mes. "Siguiente" se desactiva en el mes actual.
- Tocar el nombre del mes abre una hoja inferior con los meses del año y flechas para cambiar de año. Los meses futuros están desactivados.
- Deslizar horizontalmente sobre el resumen, los títulos de los días, el calendario o el mes vacío también cambia de mes: a la derecha, el anterior; a la izquierda, el siguiente.

## Deslizar una fila

- A la derecha la edita y a la izquierda la elimina. Hay que arrastrarla unos 96 dp; si se suelta antes, vuelve a su lugar.
- Al eliminar aparece "Movimiento eliminado" con "Deshacer", sin pedir confirmación.
- La fila recibe el gesto antes que el mes, así que los dos no se confunden.
- Un lector de pantalla ofrece "Editar" y "Eliminar" como acciones de la fila.

## Ideas aprobadas

- Estado vacío del mes: "Sin movimientos en este mes", con una invitación a registrar el primero.

## Ideas por decidir

- Calendario por intensidad: el color de cada día se hace más intenso cuanto más se gastó, en lugar de usar solo puntos.
- Movimientos futuros o recurrentes. No existen en el backlog actual.

## Pendientes

- El balance del mes lleva signo, mientras que el saldo total de Inicio no. Confirmar que está bien.
- El conmutador de vista solo tiene íconos. Si no se entiende, agregar el texto "Lista" y "Calendario". En Android llevaría descripción para lectores de pantalla.
