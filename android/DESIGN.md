# Diseño visual de Tuki

Fecha de redacción: 11-12-2026

Autor: Herberth

## Contenido

- [Principios](#principios)
- [Marca](#marca)
- [Color](#color)
- [Tipografía](#tipografía)
- [Dinero en pantalla](#dinero-en-pantalla)
- [Forma y espacio](#forma-y-espacio)
- [Componentes](#componentes)
- [Movimiento](#movimiento)
- [Accesibilidad](#accesibilidad)
- [Decisiones pendientes](#decisiones-pendientes)

Reglas visuales de la app Android: marca, color, tipografía, dinero en pantalla, componentes y movimiento. Las reglas del [AGENTS.md de la app](./AGENTS.md) mandan que colores, tipografías y componentes sigan este documento.

> **Estado: borrador.** Las decisiones de color, tipografía y movimiento se tomaron con maquetas de prueba. El diseño de cada pantalla (wireframes) se hace en TK-37 y no está aquí. Lo que no se pudo verificar o sigue sin decidir está en [Decisiones pendientes](#decisiones-pendientes).

## Principios

1. **El color cuenta el dinero.** El verde lima es lo que entra y la gama de rojo a naranja es lo que sale.
2. **El color nunca va solo.** Todo monto lleva signo, y el nivel de un gasto se distingue también por el peso de la letra.
3. **El lima resalta, no rellena.** Se usa en puntos pequeños; nunca como fondo de una tarjeta.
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

- Sobre fondo claro se usa la versión negra. El lima contra blanco tiene un contraste de 1,3 a 1, y el logo a color casi no se lee.
- No se recolorea ni se deforma el logo.

Los SVG se trazaron a partir de un PNG de 1536 por 1024, con degradados reconstruidos de colores medidos en cuatro puntos. Son una aproximación fiel pero no el original: si hay un archivo vectorial de origen, debe reemplazarlos.

## Color

Los colores se usan por su **rol**, no por su valor. En el código no hay colores escritos a mano en las pantallas.

### Roles

| Rol | Tema claro | Tema oscuro | Uso |
| --- | ---------- | ----------- | --- |
| Fondo | `#F1F4ED` | `#162420` | Fondo de la pantalla |
| Superficie | `#FFFFFF` | `#1C332E` | Tarjetas y listas |
| Borde | `#E1E6DB` | `#27443B` | Líneas de 0,5 px entre filas y tarjetas |
| Texto | `#162420` | `#F1F4ED` | Texto principal |
| Texto secundario | `#5C6B64` | `#9DB0A6` | Etiquetas, fechas, ayudas |
| Ingreso | `#3C6B14` | `#C7F25A` | Montos de ingreso y su ícono |
| Gasto grande | `#C4301B` | `#FF6347` | Gastos de importe alto |
| Gasto chico | `#B8450F` | `#FD8443` | Gastos de importe bajo y la barra "gastado del ingreso" |
| Destacada | `#162420` | `#24473A` | Tarjeta del saldo total |
| Texto sobre destacada | `#F1F4ED` | `#F1F4ED` | Cifra del saldo |
| Secundario sobre destacada | `#C9D6CE` | `#F1F4ED` | Etiqueta "Saldo total" |
| Pista | `#D6DDCF` | `#27443B` | Fondo de las barras de progreso |
| Acento lima | `#C7F25A` | `#C7F25A` | Ver [Dónde se permite el lima](#dónde-se-permite-el-lima) |
| Pastilla activa y botón flotante | fondo `#162420`, ícono `#C7F25A` | fondo `#C7F25A`, ícono `#162420` | Sección activa de la barra inferior y botón `+` |

El rojo del tema claro es oscuro a propósito: el rojo brillante `#F5452A` solo alcanza 3,3 de contraste sobre el fondo claro. En el tema oscuro, el rojo base sube a `#FF6347` porque `#FF5A3D` quedaba en 4,3 sobre la superficie.

### Contrastes medidos

Calculados con la fórmula de contraste de WCAG 2.x. El mínimo es 4,5 a 1 para texto normal y 3 a 1 para elementos gráficos.

| Par | Tema claro | Tema oscuro |
| --- | ---------- | ----------- |
| Texto sobre superficie | 16,1 | 12,1 |
| Texto sobre fondo | 14,5 | 14,5 |
| Texto secundario sobre superficie | 5,6 | 5,9 |
| Ingreso sobre superficie | 6,4 | 10,4 |
| Gasto grande sobre superficie | 5,5 | 4,6 |
| Gasto chico sobre superficie | 5,4 | 5,5 |
| Gasto grande sobre fondo | 5,0 | 5,5 |
| Gasto chico sobre fondo | 4,9 | no medido |
| Lima sobre destacada | 12,5 | 8,0 |
| Texto sobre destacada | 14,5 | 9,3 |
| Ícono sobre pastilla y botón flotante | 12,5 | 12,5 |
| Botón flotante sobre fondo | 14,5 | 12,5 |
| Relleno naranja sobre pista | 3,9 | 4,3 |
| Pista sobre superficie | 1,4 | 1,3 |

### Dónde se permite el lima

El lima intenso cansa la vista cuando ocupa áreas grandes. Solo se usa en:

- el botón flotante `+` (tema oscuro) o su ícono (tema claro);
- el avatar, con la letra oscura;
- la pastilla de la sección activa;
- la cifra de ganancia sobre la tarjeta destacada;
- el texto de ingresos en el tema oscuro.

Nunca es el fondo de una tarjeta, de una lista o de una pantalla.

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

En el tema claro, las posiciones 4 y 5 quedan por debajo de 3 a 1. Para compensarlo:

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
- Las cifras tabulares se activan en el estilo de texto con `fontFeatureSettings = "tnum"`. Esa opción no aparece en la página de fuentes de Android, así que hay que comprobarla en un dispositivo.
- La licencia de Rubik no está verificada. Antes de empaquetar el archivo hay que leer su `OFL.txt` y guardarlo junto a la fuente.

### Escala

Valores de la maqueta; se confirman con los wireframes.

| Uso | Tamaño | Peso |
| --- | ------ | ---- |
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
- **Saldo total:** se muestra sin signo. Qué hacer si es negativo está pendiente.
- **Lo que escribe la persona:** los campos de monto aceptan signo menos, como indica el [AGENTS.md de la app](./AGENTS.md).

## Forma y espacio

Valores de la maqueta; son provisionales hasta tener los wireframes.

- Tarjetas con esquinas redondeadas de 18, contenedores de ícono de 12 y chips de 16. La pastilla activa de la barra inferior es una píldora.
- Bordes de 0,5 px y sin sombras.
- Separaciones de 8, 10, 12, 14 y 16.

## Componentes

Aquí solo se define cómo se usa el color en cada componente. La disposición de las pantallas va en los wireframes.

| Componente | Regla |
| ---------- | ----- |
| Tarjeta destacada | Muestra el saldo total, con el rol Destacada de fondo. La ganancia del mes va en lima. Hay una sola por pantalla. |
| Fila de movimiento | El ícono y el monto toman el color del monto. La categoría y la fecha van en texto secundario. |
| Barra de progreso | Pista más relleno. "Gastado del ingreso" usa el color de gasto chico; cada categoría usa su color del pastel. |
| Gráfico de pastel | Colores y reglas de [Gráfico de pastel por categoría](#gráfico-de-pastel-por-categoría). En el centro va el porcentaje de la categoría mayor. |
| Barra inferior | Cinco secciones: Inicio, Movimientos, Cuentas, Categorías y Ajustes. La sección activa se marca con la pastilla, el ícono y la etiqueta en negrita; nunca solo con el fondo. |
| Botón flotante | El botón `+` registra un movimiento. Oscuro con ícono lima en el tema claro; lima con ícono oscuro en el tema oscuro. |
| Chips de filtro | El chip activo usa los mismos colores que la pastilla activa. |
| Avatar | Fondo lima y letra oscura. |

Los íconos de la barra inferior de la maqueta son dibujos de trazo fino de 1,9 de grosor. El conjunto de íconos definitivo está pendiente.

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

- Entre pantallas, `NavDisplay` de Navigation 3 acepta `transitionSpec`, `popTransitionSpec` y `predictivePopTransitionSpec`, y se pueden cambiar por destino. Está en la skill `navigation-3`.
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
| Botón `+` | Gira al presionarlo y se expande hasta el formulario |
| Entre secciones | Deslizamiento corto |
| Color de un monto que cambia | Se desvanece, no salta |

Ninguna animación debe pasar de unos 300 ms. Ese límite es una propuesta, no una regla de Android.

### Reducir movimiento

Compose respeta desde la versión 1.2 la opción del sistema "Escala de duración de animación". Lo que **no** está verificado es que la opción de accesibilidad "Quitar animaciones" ponga esa escala en cero. Hay que comprobarlo en un dispositivo. Una animación propia que no use las APIs de Compose no respeta el ajuste por sí sola.

## Accesibilidad

- El color nunca es la única señal: todo monto lleva signo y todo estado activo lleva algo más que el color de fondo.
- Los textos cumplen 4,5 a 1 de contraste y los elementos gráficos 3 a 1, salvo las excepciones de la [tabla de contrastes](#contrastes-medidos) y del pastel, que se compensan con leyenda.
- Los criterios de experiencia de uso comunes están en las [historias de usuario](../docs/producto/historias-de-usuario.md).
- Los textos visibles van en `strings.xml`, como indica el [AGENTS.md de la app](./AGENTS.md).

## Decisiones pendientes

1. **Más del 100 % del ingreso:** qué color usa la barra "gastado del ingreso" y cuándo aparece un aviso.
2. **Escala del gasto:** si "grande" y "chico" se definen por un monto fijo (provisional: Bs 150) o por el porcentaje sobre el total del mes.
3. **Conjunto de íconos:** hay que elegirlo y fijar su grosor.
4. **Barra inferior:** si las etiquetas se abrevian (en la maqueta, "Movim." y "Categ.") o se muestran solo íconos.
5. **Logo:** tamaño mínimo, zona libre, un original vectorial y el ícono adaptable de Android.
6. **Wireframes:** el diseño de cada pantalla, en TK-37.
7. **Compose:** cómo se expresan los roles de color en el código. Propuesta: roles con nombre propio en el paquete `core`, sin colores escritos a mano en las pantallas.
8. **Saldo negativo:** cómo se muestra.
9. **Pruebas en dispositivo:** cifras tabulares de Rubik, "Quitar animaciones", y cómo se ve el peso 400 en tamaños chicos.
10. **Tamaño mínimo táctil y fuente agrandada:** sin definir.
