# Categorías

Fecha de redacción: 14-12-2026

Autor: Herberth

Wireframe de las pantallas de categorías de la app Android (TK-72 a TK-75). Se abren desde [Más](./mas.md). Ocupan toda la pantalla, sin barra inferior.

## Lista

1. Flecha para volver y título.
2. Selector **Gastos | Ingresos**.
3. Una fila por categoría: ícono, nombre y cuántos movimientos tiene este mes. Tocarla la abre.
4. Botón **Nueva categoría**.

Sin categorías, se muestra un mensaje que invita a crear la primera.

## Crear y editar

1. `x` para cerrar. Si hay cambios, pide confirmar el descarte.
2. Vista previa del ícono.
3. **Nombre**, obligatorio, de hasta 30 caracteres y sin repetirse dentro del mismo tipo.
4. **Tipo:** Gasto o Ingreso. Al editar queda bloqueado.
5. **Ícono**, en una cuadrícula. TK-73 no lo pide: es un agregado del diseño.
6. **Guardar** y, al editar, **Eliminar categoría**.

Una categoría con movimientos no se elimina: un diálogo explica cuántos tiene. Sin movimientos, pide confirmación.

## Pendientes

- Actualizar TK-73 si se confirma que la categoría guarda un ícono.
- Las categorías semilla de TK-72 están sin definir; las de la maqueta son de ejemplo.
