# Pantalla Más

Fecha de redacción: 14-12-2026

Autor: Herberth

Wireframe de la pantalla Más de la app Android: el perfil, el resto de las opciones en una cuadrícula de tres columnas y el cierre de sesión. La barra inferior está en [Navegación principal](./navegacion.md).

El contenido se tomó de las opciones de la versión anterior de Tuki, sin copiar su diseño, y se contrastó con el backlog de Jira.

## Estructura, de arriba hacia abajo

1. **Título** "Más".
2. **Perfil:** tarjeta con la inicial, el nombre y el correo. Abre "Perfil y ajustes".
3. **Opciones:** Categorías y Ajustes.
4. **Próximamente:** Presupuestos, Atajos, Marcadores, Tipos de cuenta, Seguridad y Ayuda.
5. **Cerrar sesión** (TK-64), con confirmación.

Los botones de la cuadrícula son un ícono en un cuadrado redondeado con el nombre debajo, sin cajas alrededor. Las opciones que llegan después van con borde punteado y en color secundario; tocarlas avisa que llegan en una versión posterior.

## Qué entra en esta versión

| Opción | Historias en Jira | Estado |
| ------ | ----------------- | ------ |
| Categorías | TK-72 a TK-75 | Entra. Ver [Categorías](./categorias.md) |
| Perfil y ajustes | TK-85 | Entra. Ver abajo |
| Cerrar sesión | TK-64 | Entra |
| Presupuestos, Atajos, Marcadores | ninguna | Después |
| Tipos de cuenta | ninguna | Después. Ver las categorías en [Cuentas](./cuentas.md) |
| Seguridad, Ayuda | ninguna | Después |

La versión anterior tenía además traslados entre cuentas y anuncios. No tienen historia en Jira ni aparecen en esta pantalla.

## Perfil y ajustes

Una sola pantalla, a la que llegan la tarjeta de perfil y el botón Ajustes:

1. Inicial, nombre y correo (TK-85).
2. **Plan de suscripción: Free.** Todavía no hay planes de pago definidos; solo se reserva el lugar.
3. Tema, moneda y versión. Son agregados del diseño, sin historia.
4. **Cerrar sesión**, con confirmación.

Mientras carga muestra bloques que pulsan y, si falla, un mensaje con "Reintentar".

## Pendientes

- Decidir si las opciones que llegan después se muestran en la app o se ocultan hasta que existan.
- Definir los planes de pago y sus beneficios.
- Decidir si los traslados entre cuentas entran en esta versión.
