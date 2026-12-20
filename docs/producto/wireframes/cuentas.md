# Pantalla Cuentas

Fecha de redacción: 14-12-2026

Autor: Herberth

Wireframe de la pantalla Cuentas de la app Android: el balance y las cuentas agrupadas por categoría. Esta pantalla no muestra movimientos. La barra inferior está en [Navegación principal](./navegacion.md).

## Idea central

Todo es una cuenta, incluidas las personas. Las categorías de las maquetas son:

| Categoría | Forma de la tarjeta | Fondo claro | Fondo oscuro |
| --------- | ------------------- | ----------- | ------------ |
| Efectivo | Billetera: costuras y una correa lima con broche | `#EAF4CF` | `#24473A` |
| Tarjetas | Tarjeta bancaria: chip lima y señal sin contacto | `#E9ECE3` | `#12201C` |
| Billeteras digitales | Celular: marco grueso, muesca y QR | `#FFFFFF` | `#1C332E` |
| Personas | Muy redondeada, centrada, con la inicial en un círculo lima | `#FFFFFF` | `#1C332E` |

Se usan solo colores de la paleta de Tuki: las categorías se distinguen sobre todo por la forma. El rojo y el verde se reservan para el dinero. Los nombres de las cuentas de ejemplo son genéricos. La moneda oficial de la app es el boliviano (Bs); otras monedas se evaluarán en el futuro.

## Estructura, de arriba hacia abajo

1. **Cabecera.** Título "Cuentas" y el botón `+` lima para agregar una cuenta.
2. **Balance total.** Suma de las cuentas que la persona incluye, también las de personas: lo que te deben suma y lo que debes resta.
3. **Una sección por categoría.** Ícono, nombre, cantidad de cuentas, suma y una flecha. Tocar el encabezado pliega o despliega la sección; plegada sigue mostrando la suma.
4. **Tarjetas en dos columnas.** Nombre y saldo. La última tarjeta, punteada, agrega una cuenta en esa categoría.

Tocar una tarjeta abre [Movimientos](./movimientos.md#filtro-por-cuenta) filtrado por esa cuenta.

## Saldos y textos largos

- Saldo positivo de una cuenta: sin signo, en el color de texto.
- Saldo negativo (deuda): con `−` y el color de gasto.
- Personas: `+` en color de ingreso con la etiqueta "Te debe", o `−` en color de gasto con "Le debes".
- Montos como `Bs 4.486,25`. Ver [Dinero en pantalla](../../../android/DESIGN.md#dinero-en-pantalla).
- Un monto nunca se corta: se achica si no cabe. Probado hasta `Bs 1.234.567,89` en una pantalla de 320 dp.
- Un nombre largo usa hasta dos líneas y después se corta con puntos suspensivos.

## Estados

- **Sin cuentas:** un mensaje y el botón "Crear cuenta".
- **Categoría sin cuentas:** dice "Sin cuentas", sin suma, y queda la tarjeta de agregar.
- **Carga y error:** sin diseñar. TK-68 pide un indicador y un mensaje con la opción de reintentar.

## Lo que ya piden las historias de usuario

Del backlog (TK-68, TK-69, TK-70 y TK-71):

- La lista muestra nombre, tipo y saldo de cada cuenta activa; un saldo negativo se distingue por signo y color.
- Editar cambia nombre, tipo y si la cuenta se incluye en el balance total, no el saldo inicial. Archivar pide confirmación y la cuenta deja de contar en el balance.

## Propuestas descartadas

Carrusel, pila, burbujas y barra de reparto. El carrusel y la pila escondían cuentas y obligaban a elegir entre dos vistas; las burbujas y la barra no se leían bien con deudas. También se descartó dar a cada categoría un color ajeno a la paleta: no encajaba en el tema oscuro.

## Pendientes y decisiones abiertas

- **Editar y archivar:** resuelto. Con Movimientos filtrado por una cuenta, "Editar cuenta" abre un formulario con el saldo actual, el nombre y la categoría, y "Archivar cuenta". El saldo no se edita ahí, y el aviso de archivado dice cuánto deja de contar en el balance.
- **Categorías:** resuelto. Son fijas: las cuatro de este documento. Ver [Contrato de API](../../api/contrato-de-api.md#decisiones-confirmadas).
- **Personas:** resuelto. Aceptan movimientos como cualquier otra cuenta.
- **Cuentas fuera del balance total:** cada cuenta se puede incluir o no, y lo decide la persona. Falta diseñar el control en los formularios de crear y editar, cómo se distingue una cuenta excluida en la lista y si la suma de su sección la cuenta.
- **Dos formas de agregar:** el botón `+` y la tarjeta punteada. Evaluar si sobra una.
- **Formulario de cuenta:** crear está en [Formulario de nueva cuenta](./nueva-cuenta.md); editar, en "Editar y archivar".
