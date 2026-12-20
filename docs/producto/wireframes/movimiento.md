# Detalle y edición de un movimiento

Fecha de redacción: 14-12-2026

Autor: Herberth

Wireframe del detalle de un movimiento de la app Android (TK-80 y TK-81). Se abre al tocar un movimiento en [Inicio](./inicio.md) o en [Movimientos](./movimientos.md).

## Detalle

1. Flecha para volver y tipo (Gasto o Ingreso).
2. Ícono de la categoría y monto, con signo y color.
3. Categoría, cuenta, fecha y nota.
4. **Editar** y **Eliminar movimiento**. Eliminar pide confirmación.

Un movimiento que ya no existe muestra "Movimiento no encontrado".

## Edición

Reutiliza el [formulario de registro](./movimiento-nuevo.md) con los datos cargados:

- El tipo no se puede cambiar.
- El saldo "quedará en" descuenta primero el movimiento anterior.
- Cerrar con cambios pide confirmar el descarte.
