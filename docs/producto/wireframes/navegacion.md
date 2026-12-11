# Navegación principal

Fecha de redacción: 11-12-2026

Autor: Herberth

Barra inferior y botón de registro de la app Android. Valen para todas las pantallas principales. Los colores se toman por rol del [DESIGN.md](../../../android/DESIGN.md), aunque el tema claro cambió desde entonces (ver el [índice de wireframes](./README.md#cambios-que-el-designmd-debe-incorporar)).

## Barra inferior

Cuatro destinos, con la etiqueta siempre visible:

| Destino | Qué abre |
| ------- | -------- |
| Inicio | Resumen: balance, pastel y últimos movimientos. Ver [Inicio](./inicio.md) |
| Movimientos | Todos los movimientos del mes. Ver [Movimientos](./movimientos.md) |
| Cuentas | Balance y cuentas agrupadas, en carrusel o pila. Ver [Cuentas](./cuentas.md) |
| Más | Pantalla con una lista: Categorías, Ajustes y perfil. Sin diseñar |

- "Más" abre una pantalla con lista, no un menú desplegable. Así lo que guarda queda a la vista.
- Categorías y Ajustes van en "Más" porque se usan menos que las otras secciones. El `DESIGN.md` todavía las trata como secciones aparte.
- La sección activa se marca con una pastilla lima y el ícono oscuro, y la etiqueta en negrita. Nunca solo con el fondo.
- En la maqueta, "Movimientos" se abrevia como "Movim." por espacio. Falta decidir si se abrevia.

## Botón de registro

- Es un botón flotante `+`, abajo a la derecha, **fuera** de la barra.
- Se muestra en Inicio y Movimientos.
- Al tocarlo abre una hoja inferior con dos opciones: Gasto e Ingreso. El formulario de registro está sin diseñar.

Se descartó un botón central incrustado en la barra. Un agente revisor (con fuentes de Material 3 que habría que confirmar) indicó que la barra es solo para destinos y no para acciones, y que un botón central obliga a un componente propio que los lectores de pantalla no tratan como estándar.

## Comportamiento al hacer scroll

La barra tiene dos estados:

1. **Burbuja flotante** mientras queda contenido por bajar: separada de los bordes y con las esquinas redondeadas.
2. **Fundida con el borde inferior** al llegar al final: ocupa todo el ancho, pegada abajo y con las esquinas de la pantalla.

El botón `+` sube y baja con ella para no taparla. El cambio es una transición corta, de unos 300 ms.

Consideraciones:

- La lista necesita espacio extra al final para que la burbuja no tape la última fila.
- Si el contenido cabe completo en pantalla, no hay scroll y la barra queda siempre pegada abajo.
- No es el `NavigationBar` estándar de Material, así que hay que crear una barra propia. Debe conservar la accesibilidad: lector de pantalla, destino seleccionado y área táctil mínima de 48 dp.
- Para detectar el final del scroll, `LazyListState.canScrollForward` parece servir, pero **no se verificó** en la documentación oficial.

## Pendientes

- Etiquetas de la barra: abreviarlas o no.
- Diseño de la pantalla Más.
- Formulario de registro de movimientos.
- Íconos definitivos (ver el [índice de wireframes](./README.md#pendientes-generales)).
