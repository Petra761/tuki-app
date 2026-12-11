# Pantalla Cuentas

Fecha de redacción: 11-12-2026

Autor: Herberth

Wireframe de la pantalla Cuentas de la app Android: el balance, las cuentas agrupadas por categoría y las cuentas que representan personas. La barra inferior está en [Navegación principal](./navegacion.md).

## Idea central

Hay dos clases de cuentas y se muestran por separado:

- **Mis cuentas:** donde está el dinero de la persona. Se agrupan por categoría: efectivo, tarjetas (por ejemplo, varias de débito y crédito) y billeteras digitales.
- **Personas:** cuentas que representan a una persona. Un saldo positivo significa "te debe" y uno negativo, "le debes". No se suman al balance de la persona.

Los grupos de ejemplo de las maquetas son Efectivo, Tarjetas y Billeteras digitales. Los nombres de las cuentas de ejemplo son genéricos. La moneda oficial de la app es el boliviano (Bs); otras monedas se evaluarán en el futuro.

## Estructura, de arriba hacia abajo

1. **Cabecera.** Título "Cuentas", el conmutador de vista (carrusel o pila) y el botón `+` lima para agregar una cuenta.
2. **Tarjeta de balance.** Suma de las cuentas propias. Debajo, dos cifras aparte: lo que te deben y lo que debes a personas.
3. **Selector Mis cuentas | Personas.** Control de ancho completo con una pieza que se desliza.
4. **Chips de grupo** (solo en Mis cuentas): Todas, Efectivo, Tarjetas y Billeteras. Se desplazan hacia los lados si no caben.
5. **Barra de reparto** (solo en Mis cuentas): qué parte del balance está en cada cuenta. Usa tonos neutros, porque el rojo y el verde son del dinero. Solo cuenta saldos positivos.
6. **Las cuentas**, en la vista elegida.

## Vistas

Un conmutador de dos íconos cambia entre ellas.

### Carrusel

- Tarjetas que se deslizan de lado. Cada una muestra el ícono de su grupo, el nombre y el saldo.
- La última tarjeta, con borde punteado, es "Nueva cuenta" (o "Nueva persona" en Personas).
- Tocar una tarjeta la selecciona. Debajo aparecen sus últimos movimientos, el enlace "Ver todos" y los botones de editar y archivar.
- "Ver todos" abre [Movimientos](./movimientos.md#filtro-por-cuenta) filtrado por esa cuenta.

### Pila

- Tarjetas apiladas, cada una con el nombre, el grupo, el saldo y una flecha que indica que abre otra pantalla.
- **No muestra movimientos.** Tocar una tarjeta abre Movimientos con el filtro de esa cuenta ya aplicado.
- Al final, un botón punteado "Nueva cuenta".

Se descartó una tercera vista de burbujas con tamaño según el saldo. No aporta información que no den la barra de reparto y las tarjetas, no se lee bien con saldos negativos ni con muchas cuentas, y exigiría un diseño propio difícil de hacer accesible en Compose.

## Saldos

- Saldo positivo de una cuenta propia: sin signo, en el color de texto.
- Saldo negativo (deuda): con `−` y el color de gasto.
- Personas: `+` en color de ingreso con la etiqueta "Te debe", o `−` en color de gasto con "Le debes".
- Montos como `Bs 4.486,25`. Ver [Dinero en pantalla](../../../android/DESIGN.md#dinero-en-pantalla).

## Lo que ya piden las historias de usuario

Del backlog (TK-68, TK-69, TK-70 y TK-71):

- La lista muestra nombre, tipo y saldo de cada cuenta activa; un saldo negativo se distingue por signo y color.
- Sin cuentas, un mensaje invita a crear la primera. Mientras carga, un indicador; si falla la conexión, un mensaje con la opción de reintentar.
- Editar cambia nombre y tipo, no el saldo inicial. Archivar pide confirmación y la cuenta deja de contar en el balance.

## Pendientes y decisiones abiertas

- **Modelo de datos:** TK-69 propone tipos fijos (efectivo, banco o ahorro), pero el diseño usa categorías de cuentas con varias cuentas dentro. Hay que ajustar TK-68 y TK-69 y quizá agregar una historia para gestionar categorías.
- **Categorías:** si son fijas o las crea la persona.
- **Personas y el balance:** en la maqueta no se suman. TK-82 dice que el saldo total suma las cuentas activas, así que hay que decidirlo.
- **Movimientos de una persona:** qué significa registrar uno (un préstamo no es un gasto) y cómo cambia su saldo.
- **Total del grupo:** la tarjeta de balance no cambia al elegir un grupo. Idea: mostrar el total del grupo.
- **Barra de reparto:** no muestra deudas y sus tonos vecinos se parecen (contraste menor a 3 entre ellos). Tiene una descripción con los porcentajes para lectores de pantalla. Evaluar una leyenda o quitarla.
- **Estados:** falta diseñar el vacío por grupo, el de carga y el de error.
- **Formulario de cuenta:** crear y editar, sin diseñar.
- **Accesibilidad:** los selectores usan roles de pestaña, pero falta el manejo con flechas del teclado.
