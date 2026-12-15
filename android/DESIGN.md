# Diseño visual de Tuki

Fecha de redacción: 14-12-2026

Autor: Herberth

## Contenido

- [Principios](#principios)
- [Marca](#marca)
- [Color](#color)
- [Tipografía](#tipografía)
- [Dinero en pantalla](#dinero-en-pantalla)
- [Forma y espacio](#forma-y-espacio)
- [Componentes](#componentes)
- [Carga, error y vacío](#carga-error-y-vacío)
- [Movimiento](#movimiento)
- [Accesibilidad](#accesibilidad)
- [Decisiones pendientes](#decisiones-pendientes)

Reglas visuales de la app Android: marca, color, tipografía, dinero en pantalla, componentes y movimiento. Las reglas del [AGENTS.md de la app](./AGENTS.md) mandan que colores, tipografías y componentes sigan este documento.

> **Estado: borrador.** Los valores salen del prototipo de pantallas hecho en TK-37; los wireframes describen cada pantalla y no se repiten aquí. La app ya usa la marca, los colores, la tipografía, las formas, la barra inferior, el botón `+` y la hoja inferior; el resto todavía no se probó en ella. Lo que sigue sin verificar o sin decidir está en [Decisiones pendientes](#decisiones-pendientes).

## Principios

1. **El color cuenta el dinero.** El verde lima es lo que entra y la gama de rojo a naranja es lo que sale.
2. **El color nunca va solo.** Todo monto lleva signo, y el nivel de un gasto se distingue también por el peso de la letra.
3. **El lima marca la acción y la selección.** Rellena botones principales y lo elegido; no se usa como fondo de pantallas ni de listas.
4. **Tema claro y oscuro con los mismos roles.** Cada rol de color tiene un valor por tema.
5. **El movimiento explica, no decora.** Cada animación comunica un cambio de estado.

## Marca

El logo es una billetera con una tarjeta lima detrás y otra de naranja a rojo. Los archivos están en `docs/assets/marca/`:

| Archivo | Cuándo usarlo |
| ------- | ------------- |
| `tuki-logo-color.svg` | Principal, sobre fondos oscuros |
| `tuki-logo-blanco.svg` | Un solo tono, sobre fondos oscuros o de color |
| `tuki-logo-negro.svg` | Sobre fondos claros, impresos o sobre el lima |
| `tuki-logo-color-fondo-oscuro.svg` | Cuadrado redondeado con fondo `#0B1D0F`; base del ícono de la app |

Reglas:

- El lima contra blanco tiene un contraste de 1,3 a 1. Sobre fondo claro el logo a color del prototipo (bienvenida y carga) se lee poco en sus partes lima; donde deba leerse bien se usa la versión negra.
- No se recolorea ni se deforma el logo.

### Ícono de la app

Es un ícono adaptable: el logo a color sobre el fondo `#0B1D0F`, igual en tema claro y oscuro.

- El logo mide 50 dp de ancho. La [guía oficial de íconos adaptables](https://developer.android.com/develop/ui/compose/system/icon_design_adaptive) pide entre 48 y 66 dp, dentro de una capa de 108 dp.
- Para los íconos temáticos (Android 13 o más) se usa la silueta del mismo logo, en un solo color.
- Está en `res/mipmap-anydpi/ic_launcher.xml` y `res/drawable/ic_launcher_foreground.xml`. Si cambia el SVG, hay que volver a generar el segundo.

Los SVG se trazaron a partir de un PNG de 1536 por 1024, con degradados reconstruidos de colores medidos en cuatro puntos. Son una aproximación fiel pero no el original: si hay un archivo vectorial de origen, debe reemplazarlos.

## Color

Los colores se usan por su **rol**, no por su valor. En el código no hay colores escritos a mano en las pantallas: los roles están en `TukiColors.kt`, en el mismo orden que la tabla, y se usan por nombre, como `TukiTheme.colors.income`. Un valor se cambia primero aquí y después en ese archivo.

### Roles

| Rol | Tema claro | Tema oscuro | Uso |
| --- | ---------- | ----------- | --- |
| Fondo | `#F6F7F3` | `#162420` | Fondo de la pantalla |
| Superficie | `#FFFFFF` | `#1C332E` | Chips, mosaicos de ícono y tarjetas |
| Borde | `#E3E6DF` | `#27443B` | Líneas de 0,5 px entre filas |
| Texto | `#1B1F1D` | `#F1F4ED` | Texto principal |
| Texto secundario | `#5E6662` | `#9DB0A6` | Etiquetas, fechas, ayudas y línea de los campos |
| Ingreso | `#3C6B14` | `#C7F25A` | Montos de ingreso, foco e indicador de carga |
| Gasto grande | `#C4301B` | `#FF6347` | Gastos de importe alto |
| Gasto chico | `#B8450F` | `#FD8443` | Gastos de importe bajo y la barra "gastado del ingreso" |
| Gasto sobre destacada, error y eliminar | `#C4301B` | `#FF9078` | Gastos en la tarjeta destacada, errores y acciones que borran o cierran |
| Destacada | `#EAF4CF` | `#24473A` | Tarjeta del saldo total y del plan |
| Texto sobre destacada | `#1B1F1D` | `#F1F4ED` | Cifra del saldo |
| Secundario sobre destacada | `#4D5750` | `#C9D6CE` | Etiquetas de la tarjeta |
| Lima | `#C7F25A` | `#C7F25A` | Ver [Dónde se permite el lima](#dónde-se-permite-el-lima) |
| Texto sobre lima | `#1B1F1D` | `#162420` | Botón principal, pastilla activa y botón `+` |
| Pista | `#DDE2D8` | `#27443B` | Fondo de las barras y bloques de carga |
| Pista del selector | `#E9ECE3` | `#1C332E` | Fondo del selector segmentado |
| Pieza del selector | `#FFFFFF` | `#2C5446` | Opción elegida del selector |
| Barra inferior | `#FFFFFF` | `#12201C` | Fondo de la navegación |

El rojo del tema claro es oscuro a propósito: el rojo brillante `#F5452A` solo alcanza 3,3 de contraste sobre un fondo claro. En el tema oscuro, el rojo base sube a `#FF6347` porque `#FF5A3D` quedaba en 4,3 sobre la superficie. Sobre la tarjeta destacada oscura, `#FF6347` da 3,5 y por eso se usa `#FF9078`.

El rojo de error y de eliminar es el mismo del gasto. Es la única excepción a que el rojo signifique dinero, y siempre va con un texto o un ícono.

### Contrastes medidos

Calculados con la fórmula de contraste de WCAG 2.x. El mínimo es 4,5 a 1 para texto normal y 3 a 1 para elementos gráficos.

| Par | Tema claro | Tema oscuro |
| --- | ---------- | ----------- |
| Texto sobre fondo | 15,5 | 14,5 |
| Texto sobre superficie | 16,7 | 12,1 |
| Texto secundario sobre fondo | 5,5 | 7,0 |
| Texto secundario sobre superficie | 5,9 | 5,9 |
| Ingreso sobre fondo | 5,9 | 12,5 |
| Gasto grande sobre fondo | 5,2 | 5,5 |
| Gasto grande sobre superficie | 5,5 | 4,6 |
| Gasto chico sobre fondo | 5,0 | 6,5 |
| Texto sobre destacada | 14,6 | 9,3 |
| Secundario sobre destacada | 6,6 | 6,9 |
| Ingreso sobre destacada | 5,5 | 8,0 |
| Gasto sobre destacada | 4,8 | 4,7 |
| Texto sobre lima | 12,9 | 12,5 |
| Relleno de gasto chico sobre pista | 4,1 | 4,3 |
| Destacada sobre fondo | 1,1 | 1,6 |
| Lima sobre fondo | 1,2 | 12,5 |

La tarjeta destacada casi no se separa del fondo claro: se distingue por forma y tinte, no por contraste. Lo mismo pasa con el lima como relleno en tema claro; por eso lo elegido lleva además negrita y, en mosaicos de categoría, un borde.

### Dónde se permite el lima

- Botón principal, botón `+`, pastilla de la sección activa y chip activo.
- Lo elegido: categoría, categoría de cuenta e ícono.
- Avatar y detalles de las tarjetas de cuenta.
- El texto de ingresos y el anillo de carga en el tema oscuro.
- La decoración de la pantalla de acceso con correo.

La tarjeta destacada del tema claro usa un lima muy pálido (`#EAF4CF`), no el lima intenso. Nunca es el fondo de una pantalla ni de una lista.

### Gasto grande y gasto chico

El rojo oscuro y el naranja quemado del tema claro tienen casi la misma luminosidad, por lo que no se distinguen por color para algunas personas. Por eso el nivel se marca también con el peso de la letra: **600 para el gasto grande y 400 para el chico**.

En la maqueta, un gasto es "grande" desde Bs 150 (15.000 centavos). Ese umbral es provisional: ver [Decisiones pendientes](#decisiones-pendientes).

### Gráfico de pastel por categoría

Las categorías se ordenan de mayor a menor gasto y toman los colores de esta escala, de rojo a naranja claro:

| Posición | Tema claro | Contraste sobre blanco | Tema oscuro | Contraste sobre superficie |
| -------- | ---------- | ---------------------- | ----------- | -------------------------- |
| 1 | `#9E2212` | 7,8 | `#F5452A` | 3,7 |
| 2 | `#C4301B` | 5,5 | `#F8603A` | 4,3 |
| 3 | `#E0622A` | 3,5 | `#FD8443` | 5,5 |
| 4 | `#F29A5C` | 2,2 | `#FF9457` | 6,2 |
| 5 | `#F8C9A4` | 1,5 | `#FFB27C` | 7,6 |

Los ingresos usan una escala de verdes: en claro `#2D5410`, `#4F8A1C`, `#86B83F`, `#BFDC8A` y `#DDEBB8`; en oscuro `#C7F25A`, `#A9D645`, `#8BB838`, `#6D9A2C` y `#557E22`. Sus contrastes no están medidos.

En el tema claro, las posiciones 4 y 5 de gasto quedan por debajo de 3 a 1. Para compensarlo:

- Las porciones llevan un separador entre ellas.
- Toda porción tiene una leyenda con su monto y su porcentaje.
- Las barras de progreso y los cuadrados de la leyenda llevan un borde fino oscuro translúcido en el tema claro.

## Tipografía

La tipografía de la app es **Rubik**. Se eligió entre varias opciones por su tono cercano y porque tiene cifras tabulares, que alinean los montos en columna.

Lo verificado en el archivo oficial `Rubik[wght].ttf` (repositorio `google/fonts`):

- Es una fuente variable con un eje de peso de 300 a 900.
- Incluye la característica de cifras tabulares (`tnum`).
- Cubre las letras y signos del español: tildes, `ñ`, `¿`, `¡`, los números y los signos `+`, `−` y `%`.

### Cómo se empaqueta

- Va dentro de la app, en `res/font`, no se descarga. La [documentación de Android sobre fuentes](https://developer.android.com/develop/ui/compose/text/fonts) dice que las fuentes variables no funcionan como fuentes descargables, y así la app tampoco depende de la red.
- Las fuentes variables exigen Android 8 (API 26) o más. Coincide con el `minSdk` 26 de la app.
- Las cifras tabulares se activan en el estilo de texto con `fontFeatureSettings = "tnum"`. Comprobado en un celular: `Bs 1.111,11` y `Bs 8.888,88` miden 712 y 713 px de ancho.
- La licencia de Rubik es la SIL Open Font License 1.1. Permite incluir la fuente en la app si el aviso de autoría y la licencia van con cada copia; por eso están en `assets/licenses/rubik-OFL.txt`.

### Escala

Valores del prototipo. En el código están en `TukiTypography.kt`, que indica qué estilo de Material corresponde a cada uso.

| Uso | Tamaño | Peso |
| --- | ------ | ---- |
| Monto al registrar o en el detalle | 40 a 44, menor si es largo | 700 |
| Saldo total | 32 | 700 |
| Título de pantalla | 19 | 600 |
| Título de sección | 16 | 600 |
| Texto y filas | 14 | 400 o 500 |
| Monto de gasto grande o ingreso | 14 | 600 |
| Monto de gasto chico | 14 | 400 |
| Etiquetas y texto secundario | 12 | 400 |
| Etiquetas de la barra inferior | 11 | 400, y 700 en la sección activa |

Todas las cifras usan cifras tabulares.

## Dinero en pantalla

El dinero se guarda y se transmite como entero en centavos. La conversión a bolivianos ocurre solo al mostrar, como explica [Arquitectura](../docs/arquitectura/arquitectura.md#dinero).

- **Formato:** `Bs 4.486,25`. Punto para los miles y coma para los decimales; `Bs` va antes de la cifra.
- **Signo:** los movimientos y los totales de ingresos y gastos llevan `+` o `−`, con un espacio antes de `Bs`. El signo menos es el carácter `−` (U+2212), no un guion.
- **Color y peso:** el signo va siempre, además del color. El nivel del gasto se distingue por el peso, como indica [Gasto grande y gasto chico](#gasto-grande-y-gasto-chico).
- **Saldo total:** se muestra sin signo si es positivo y con `−` si es negativo.
- **Lo que escribe la persona:** el [AGENTS.md de la app](./AGENTS.md) pide que los campos de monto acepten signo menos. En el prototipo, al registrar se elige "Reembolso" o "Devolución", y al crear una cuenta, "Tengo" o "Debo".
- **Montos largos:** la letra se achica; nunca se cortan.

## Forma y espacio

| Elemento | Esquinas |
| -------- | -------- |
| Tarjeta destacada, hojas y diálogos | 28 |
| Botón principal (52 de alto) | píldora |
| Barra inferior | 30 |
| Chips y botones de cuenta o fecha | píldora |
| Mosaico de ícono y fila de movimiento | 14 |
| Botón de volver, cerrar o agregar | círculo |

- El ícono de una categoría va en un cuadrado redondeado. El círculo queda para avatares y personas.
- Las tarjetas de cuenta tienen una forma por categoría: billetera para efectivo, tarjeta para las tarjetas, teléfono para las billeteras digitales y muy redondeada para las personas.
- Bordes de 0,5 px y sin sombras. Margen lateral de 16; separaciones de 6 a 16.
- No se apilan cajas dentro de cajas.

## Componentes

Aquí se define cómo se usa cada pieza. La disposición de cada pantalla va en los wireframes.

| Componente | Regla |
| ---------- | ----- |
| Cabecera | Pestañas: título a la izquierda. Pantallas secundarias: flecha para volver si solo se consulta, `x` para cerrar si se edita. |
| Barra inferior | Cuatro destinos: Inicio, Movimientos ("Movim."), Cuentas y Más. Flota como una burbuja y se funde con el borde al final de una pantalla que se desplaza. La sección activa lleva pastilla, ícono y etiqueta en negrita. |
| Botón `+` | Lima con ícono oscuro, solo en Inicio y Movimientos. Abre una hoja con Gasto e Ingreso. La lista deja espacio para que no tape el último elemento. |
| Botón principal | Uno por pantalla, lima, ancho completo y abajo. Se ve apagado mientras falten datos y al tocarlo dice qué falta. |
| Acción destructiva | Texto en color de error con ícono, debajo del botón principal. Pide confirmación. |
| Campo de texto | Línea simple: etiqueta arriba y línea de 1,5 en color secundario; 3 con foco o error, sin mover el contenido. |
| Selector segmentado | Pista y una sola pieza elegida, en negrita. Sin marca de verificación. |
| Chips de filtro | El activo usa lima. |
| Fila de lista | 56 de alto, separadas por una línea; sin caja. |
| Fila de movimiento | Ícono con un tinte del color del monto, nombre, categoría y monto. |
| Tarjeta destacada | Saldo o plan. Una por pantalla. |
| Diálogo | Para confirmar. Acciones en una fila: cancelar y la acción en lima. |
| Hoja inferior | Para elegir: tipo de movimiento, cuenta o fecha. |
| Teclado de monto | Propio de la app, al registrar un movimiento. |
| Gráfico de pastel | Colores y reglas de [Gráfico de pastel por categoría](#gráfico-de-pastel-por-categoría). En el centro va el porcentaje de la categoría mayor. |
| Barra de progreso | "Gastado del ingreso" usa el color de gasto chico. |
| Avatar | Fondo lima y letra oscura. |

### Íconos

La app usa [Tabler Icons](https://tabler.io/icons), los mismos del prototipo, en su versión de línea con grosor 2 y puntas redondeadas.

- Cada ícono se convierte a un vector de Android en `res/drawable`, con el nombre `ic_` y guiones bajos. Solo se agregan los que se usan.
- Tienen licencia MIT, guardada en `assets/licenses/tabler-icons-LICENSE.txt`.
- No se mezclan con íconos de otro conjunto.

## Carga, error y vacío

| Caso | Qué se muestra |
| ---- | -------------- |
| Carga una lista o una pantalla | Bloques con la forma del contenido, que pulsan |
| Una tarea que tarda | Anillo que gira alrededor del logo, a pantalla completa, con un mensaje; pasados 8 segundos (provisional) avisa que está tardando |
| Falla la conexión | "Sin conexión", una explicación y "Reintentar" |
| No hay datos | Ícono, título corto y qué hacer para empezar |

## Movimiento

La app debe sentirse dinámica, pero cada animación comunica algo: un valor que cambia, un elemento que aparece o una sección que se abre.

### Herramientas de Compose

Según la [guía oficial de animaciones](https://developer.android.com/develop/ui/compose/animation/introduction):

| Caso | API |
| ---- | --- |
| Mostrar u ocultar contenido | `AnimatedVisibility` |
| Cambios de tamaño automáticos | `Modifier.animateContentSize()` |
| Cambiar entre contenidos distintos | `AnimatedContent` |
| Animar un valor suelto | `animate*AsState` |
| Animar varios valores a la vez | `Transition` |
| Animación continua | `InfiniteTransition` |
| Una pieza que viaja entre pantallas | `sharedElement` y `sharedBounds`, descritas en [elementos compartidos](https://developer.android.com/develop/ui/compose/animation/shared-elements) |

- Entre pantallas, la app usa Navigation Compose. `NavHost` acepta `enterTransition`, `exitTransition`, `popEnterTransition` y `popExitTransition`, y se pueden cambiar por destino. Por ahora quedan las que trae por defecto.
- Para íconos vectoriales animados, Android ofrece `AnimatedImageVector` y `rememberAnimatedVectorPainter`, que piden `minSdk` 21 o más, según la [guía rápida](https://developer.android.com/develop/ui/compose/quick-guides/content/display-animated-image.md.txt). Cómo se crean esos archivos animados está pendiente.
- Lo que cambia rápido (opacidad, escala, rotación) se lee dentro de `Modifier.graphicsLayer { }` para no recomponer en cada cuadro. Está en la skill `jetpack-compose-performance`.

### Animaciones de Tuki

Es una propuesta, probada en la maqueta:

| Dónde | Qué pasa |
| ----- | -------- |
| Saldo total | La cifra cuenta hasta su valor al entrar a Inicio |
| Pastel y barras | Se dibujan al entrar a la pantalla, una porción tras otra |
| Barra inferior | El ícono de la sección activa da un pequeño salto |
| Listas | Las filas entran escalonadas y salen suavemente al borrarse |
| Botón `+` | Gira al presionarlo; la hoja sube desde abajo |
| Entre secciones | Deslizamiento corto |
| Color de un monto que cambia | Se desvanece, no salta |

Ninguna animación debe pasar de unos 300 ms. Ese límite es una propuesta, no una regla de Android.

### Reducir movimiento

Con movimiento reducido, el anillo de carga no gira: se atenúa y vuelve.

Compose respeta desde la versión 1.2 la opción del sistema "Escala de duración de animación". Lo que **no** está verificado es que la opción de accesibilidad "Quitar animaciones" ponga esa escala en cero. Hay que comprobarlo en un dispositivo. Una animación propia que no use las APIs de Compose no respeta el ajuste por sí sola.

## Accesibilidad

- El color nunca es la única señal: todo monto lleva signo y todo estado activo lleva algo más que el color de fondo.
- Los textos cumplen 4,5 a 1 de contraste y los elementos gráficos 3 a 1, salvo las excepciones de la [tabla de contrastes](#contrastes-medidos) y del pastel, que se compensan con leyenda.
- Los criterios de experiencia de uso comunes están en las [historias de usuario](../docs/producto/historias-de-usuario.md).
- Los textos visibles van en `strings.xml`, como indica el [AGENTS.md de la app](./AGENTS.md).

## Decisiones pendientes

1. **Más del 100 % del ingreso:** qué color usa la barra "gastado del ingreso" y cuándo aparece un aviso.
2. **Escala del gasto:** si "grande" y "chico" se definen por un monto fijo (provisional: Bs 150) o por el porcentaje sobre el total del mes.
3. **Logo:** tamaño mínimo, zona libre y un original vectorial. Los SVG de `docs/assets/marca/` todavía no están en `develop`: llegan con TK-36. Falta revisar las normas de marca del botón de Google.
4. **Área táctil:** el prototipo tiene piezas de 36 a 44 (chips y flechas). En la app deben responder en 48 dp.
5. **Pantallas bajas y fuente agrandada:** registrar un movimiento no cabe entero en unos 570 dp de alto; sin probar con letra grande.
6. **Gestos:** deslizar para cambiar de mes, sin diseño.
7. **Animaciones en la app:** la barra como burbuja, el giro del botón `+` y las transiciones entre pantallas. Se hacen en una pasada posterior.
8. **Pruebas en dispositivo:** "Quitar animaciones" y cómo se ve el peso 400 en tamaños chicos.
