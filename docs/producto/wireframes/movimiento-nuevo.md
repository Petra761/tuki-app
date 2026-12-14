# Registrar un gasto o un ingreso

Fecha de redacción: 14-12-2026

Autor: Herberth

Wireframe de la pantalla para registrar un movimiento en la app Android (TK-76, TK-77 y TK-79). Ocupa toda la pantalla, sin barra inferior. Se abre desde el botón `+` eligiendo Gasto o Ingreso.

## Estructura, de arriba hacia abajo

1. `x` para cerrar y selector **Gasto | Ingreso**.
2. **Monto** grande, con signo y color: `−` en color de gasto, `+` en color de ingreso.
3. Cómo quedará el saldo: "Efectivo quedará en Bs 424,50".
4. Chips de **cuenta** (Efectivo por defecto) y **fecha** (hoy por defecto). Cada uno abre una hoja inferior.
5. **Categorías** en cuadrícula de cuatro columnas. Cambian según el tipo.
6. **Nota** opcional, de hasta 100 caracteres, con campo de [línea simple](./README.md#campos-de-texto), y a su lado el botón "Reembolso" (en ingresos, "Devolución").
7. **Teclado de monto** propio y botón **Guardar**.

## Reglas

- El monto se guarda en centavos enteros. Admite dos decimales y hasta `Bs 99.999.999,99`; los montos largos se achican.
- No puede ser 0. Guardar se ve apagado hasta que hay monto y categoría, y al tocarlo dice qué falta.
- Un gasto resta y un ingreso suma. "Reembolso" o "Devolución" invierte el signo.
- La fecha no puede ser futura. Si no es del año actual, se muestra el año.
- Cerrar con monto, categoría o nota escritos pide confirmar el descarte.
- Al cambiar entre Gasto e Ingreso se borran la categoría y el reembolso.

## Para quien lo implemente en Android

Son recomendaciones sin probar en la app:

- Usar el `DatePicker` de Material para "Otra fecha".
- Ocultar el teclado de monto mientras se escribe la nota, para que no convivan dos teclados.
- En pantallas de unos 570 dp de alto no cabe todo: dejar fijos el teclado y Guardar, y que se desplace lo de arriba.

## Pendientes

- **Cuentas de personas:** no se pueden elegir. Falta decidir qué significa registrar en ellas, porque un préstamo no es un gasto.
- **Categorías:** las de la maqueta son de ejemplo. TK-76 pide las de la persona.
- **Traslados entre cuentas:** sin historia ni diseño.
- Estados de guardando y de error de conexión: sin diseñar.
- Editar y eliminar un movimiento (TK-80 y TK-81): sin diseñar.
