# Formulario de nueva cuenta

Fecha de redacción: 14-12-2026

Autor: Herberth

Wireframe del formulario para crear una cuenta en la app Android. Ocupa toda la pantalla, sin barra inferior. Se llega desde [Cuentas](./cuentas.md).

## Cómo se llega y cómo se sale

- El botón `+` de la cabecera de Cuentas abre el formulario con Efectivo elegido.
- La tarjeta "Agregar" de una categoría lo abre con esa categoría ya elegida.
- La `x` cierra sin guardar. Guardar vuelve a Cuentas.

## Estructura, de arriba hacia abajo

1. **Cabecera:** `x` y título "Nueva cuenta".
2. **Tarjeta de muestra:** se actualiza mientras se escribe, con la forma de la categoría.
3. **Categoría:** Efectivo, Tarjeta, Billetera o Persona. La elegida va en lima y con una marca.
4. **Nombre:** hasta 50 caracteres, con contador.
5. **Saldo inicial:** primero se elige "Tengo" o "Debo" y después se escribe el monto. El selector va arriba para que el teclado no lo tape.
6. **Guardar cuenta:** botón lima al pie.

Para personas cambian las etiquetas: "Nombre de la persona", y "Me debe" o "Le debo".

El nombre y el monto usan campos de [línea simple](./README.md#campos-de-texto).

## Reglas del monto

- El dinero se guarda en centavos enteros, nunca con decimales flotantes.
- El signo se elige con el selector; no se escribe.
- Al teclear, el punto vale como coma decimal. Se admiten dos decimales.
- Al pegar, `1.500` y `1.234,56` se leen con separador de miles, y un monto con signo menos marca "Debo".
- El máximo es `Bs 99.999.999,99`; si se supera, se avisa.
- Vacío equivale a 0.

## Estados

- **Sin nombre:** el botón se ve apagado. Si se toca, aparece "Escribe un nombre para guardar".
- **Guardando, error al guardar y nombre repetido:** sin diseñar.

## Para quien lo implemente en Android

Es una recomendación sin probar en la app: usar `imePadding()` para que el teclado no tape el campo ni el botón, y las acciones de teclado "Siguiente" en el nombre y "Listo" en el monto.

## Pendientes

- Confirmar si dos cuentas pueden tener el mismo nombre.
- Decidir el máximo real del saldo con el backend.
- Editar una cuenta: sin diseñar. TK-70 permite cambiar nombre y tipo, no el saldo inicial.
- TK-69 propone los tipos efectivo, banco y ahorro, distintos de estas categorías. Hay que alinear el ticket.
