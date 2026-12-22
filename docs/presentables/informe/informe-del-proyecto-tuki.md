# Informe del proyecto Tuki

Fecha de redacción: 22-12-2026

Autor: Herberth

> Borrador de trabajo. Es el documento que la guía de la materia llama “Memoria del Proyecto”. El Word y el PDF se hacen cuando esté clara la rúbrica final.

## Índice

- [1. Portada y ficha técnica](#1-portada-y-ficha-técnica)
- [2. Resumen ejecutivo](#2-resumen-ejecutivo)
- [3. Introducción](#3-introducción)
  - [3.1 Contexto del desarrollo móvil](#31-contexto-del-desarrollo-móvil)
  - [3.2 Por qué funcionar sin conexión](#32-por-qué-funcionar-sin-conexión)
  - [3.3 Alcance del documento](#33-alcance-del-documento)
  - [3.4 Diferencias con la guía de la materia](#34-diferencias-con-la-guía-de-la-materia)
- [4. Planteamiento del problema](#4-planteamiento-del-problema)
  - [4.1 El problema: no saber en qué se va el dinero](#41-el-problema-no-saber-en-qué-se-va-el-dinero)
  - [4.2 Consecuencias](#42-consecuencias)
  - [4.3 Qué propone Tuki](#43-qué-propone-tuki)
  - [4.4 Mirada al agro: el pequeño productor de uva](#44-mirada-al-agro-el-pequeño-productor-de-uva)
  - [4.5 Delimitación](#45-delimitación)
  - [4.6 Justificación: ODS y emprendedurismo responsable](#46-justificación-ods-y-emprendedurismo-responsable)
- [5. Objetivos](#5-objetivos)
  - [5.1 Objetivo general](#51-objetivo-general)
  - [5.2 Objetivos específicos](#52-objetivos-específicos)
- [6. Descripción técnica del software](#6-descripción-técnica-del-software)
  - [6.1 Especificación de requerimientos](#61-especificación-de-requerimientos)
  - [6.2 Tecnologías y marco de desarrollo](#62-tecnologías-y-marco-de-desarrollo)
  - [6.3 Diseño de datos y clases](#63-diseño-de-datos-y-clases)
  - [6.4 Arquitectura del sistema](#64-arquitectura-del-sistema)
  - [6.5 Concurrencia, errores y hardware](#65-concurrencia-errores-y-hardware)
  - [6.6 Empaquetado y seguridad](#66-empaquetado-y-seguridad)
- [7. Pruebas y validación de resultados](#7-pruebas-y-validación-de-resultados)
  - [7.1 Pruebas automáticas](#71-pruebas-automáticas)
  - [7.2 Matriz de pruebas funcionales](#72-matriz-de-pruebas-funcionales)
  - [7.3 Resiliencia sin conexión en un celular real](#73-resiliencia-sin-conexión-en-un-celular-real)
  - [7.4 Problemas encontrados y cómo se resolvieron](#74-problemas-encontrados-y-cómo-se-resolvieron)
  - [7.5 Pruebas de rendimiento](#75-pruebas-de-rendimiento)
- [8. Conclusiones y recomendaciones](#8-conclusiones-y-recomendaciones)
  - [8.1 Cumplimiento de los objetivos](#81-cumplimiento-de-los-objetivos)
  - [8.2 Conclusiones](#82-conclusiones)
  - [8.3 Recomendaciones](#83-recomendaciones)
- [9. Referencias y anexos](#9-referencias-y-anexos)
  - [9.1 Referencias bibliográficas](#91-referencias-bibliográficas)
  - [Anexo A. Capturas](#anexo-a-capturas)
  - [Anexo B. Glosario](#anexo-b-glosario)
  - [Anexo C. Reparto del trabajo](#anexo-c-reparto-del-trabajo)
  - [Anexo D. Dónde está cada cosa](#anexo-d-dónde-está-cada-cosa)
  - [Anexo E. Servicios del servidor](#anexo-e-servicios-del-servidor)

## 1. Portada y ficha técnica

**Tabla 1.** Datos de la portada

| Dato | Valor |
| --- | --- |
| **Universidad** | **[COMPLETAR: universidad]** |
| **Facultad** | **[COMPLETAR: facultad]** |
| **Carrera** | **[COMPLETAR: carrera]** |
| **Docente** | **[COMPLETAR: nombre del docente]** |
| **Integrantes** | Herberth **[COMPLETAR: apellidos]**, Alejandro Garzon, Jorge Gonzales, Ivar Tarifa y Marcelo Llanos<br>**[COMPLETAR: revisar los nombres completos de los cinco]** |
| **Lugar y fecha** | Tarija, Bolivia, 22 de diciembre de 2026 |

**Tabla 2.** Datos del proyecto

| Dato | Valor |
| --- | --- |
| **Proyecto** | Tuki, aplicación Android de finanzas personales |
| **Asignatura** | SIS-0180 |
| **Versión entregada** | 0.2.0, publicada el 22 de diciembre de 2026 |
| **Repositorio** | <https://github.com/Petra761/tuki-app> |
| **Instalador (APK)** | <https://github.com/Petra761/tuki-app/releases/latest/download/tuki.apk><br>Es el archivo `app-release.apk` que genera Gradle, publicado con el nombre `tuki.apk`. |
| **Página de la versión** | <https://github.com/Petra761/tuki-app/releases/tag/v0.2.0> |
| **Servidor** | <https://tuki-gateway.onrender.com/api/v1/health> |
| **Requisito del celular** | Android 8 o superior (`minSdk = 26`) |
| **Identificador** | `bo.tuki.app`, `versionCode` 2 |
| **Tamaño del APK** | 12,4 MB |

**Cómo instalarlo.** Se abre el enlace del instalador desde el celular, se permite instalar apps desde el navegador cuando Android lo pida y se entra con correo, Google o GitHub. La primera conexión puede tardar cerca de un minuto, porque el servidor gratuito se apaga cuando nadie lo usa y tiene que encenderse.

El reparto del trabajo entre los cinco integrantes está en el Anexo C.

## 2. Resumen ejecutivo

Un estudiante que maneja efectivo, pagos QR, tarjeta y deudas con amigos pierde de vista en qué gasta. Tuki es una app Android que reúne esas cuentas, registra gastos e ingresos y muestra el saldo y el resumen del mes, incluso sin internet. La app usa Kotlin y Jetpack Compose, separa cada función en datos, dominio e interfaz, y guarda todo en una base local. Los cambios suben al servidor con “Sincronizar ahora”. El servidor, en .NET 10, separa los datos de cada usuario y maneja el dinero en centavos enteros. Se publicó la versión 0.2.0 como APK firmado, con 209 pruebas automáticas de la app y 245 del servidor sin fallos. Quedan pendientes las mediciones de rendimiento. La app también podría servirle a un pequeño productor para seguir los costos de una cosecha, aunque no tiene funciones agrícolas.

**Palabras clave:** finanzas personales, Android, Kotlin, sin conexión, sincronización, arquitectura limpia.

## 3. Introducción

### 3.1 Contexto del desarrollo móvil

El celular es hoy la herramienta con la que se paga y se cobra. El Banco Central de Bolivia (BCB, 2026) informa que en 2025 los pagos con QR crecieron 131 % respecto a 2024 y que el 52 % de ellos fue por montos menores a Bs 50. Son pagos chicos y muy frecuentes: justo los que nadie anota.

En el país, además, casi todos los celulares son Android: en noviembre de 2026 representaban el 92,62 % del uso de sistemas operativos móviles (StatCounter, 2026). Por eso una app solo para Android llega a la mayoría de las personas a las que apunta este proyecto.

### 3.2 Por qué funcionar sin conexión

Una app **offline-first** (que funciona primero sin conexión) lee y guarda los datos en el propio celular y usa internet solo para mantener una copia en el servidor. La guía oficial de Android recomienda que la base local sea la fuente de la que leen las pantallas, para que la app se vea igual con o sin red (Android Developers, 2026a).

Para anotar gastos esto es decisivo. Si la app exige conexión en el momento de pagar un pasaje o un almuerzo, la persona lo deja para después y se olvida. En Tuki, registrar un movimiento nunca espera al servidor.

La guía de la materia también pide hablar de arquitectura **multiplataforma**, es decir, un mismo código para Android y iPhone. Tuki no es multiplataforma: es una app nativa de Android. La idea de offline-first no depende de eso, y la sección 3.4 explica la decisión.

### 3.3 Alcance del documento

Este informe describe la versión 0.2.0: el problema, los objetivos, cómo está hecha por dentro, qué se probó y qué falta. Está escrito para que cualquier integrante del equipo, aunque no haya programado una parte, pueda entenderla y explicarla.

- Cada concepto técnico se explica la primera vez que aparece. El Anexo B los reúne en un glosario.
- Cada afirmación técnica nombra el archivo que la respalda. El Anexo D dice en qué carpeta está cada uno.
- Lo que no se hizo o no se midió se dice de forma expresa. Los datos por llenar llevan la marca COMPLETAR o PENDIENTE entre corchetes.

### 3.4 Diferencias con la guía de la materia

El proyecto se apartó de la guía en varios puntos. Se declaran aquí, con la razón y con lo que se pierde en cada caso.

**Tabla 3.** Lo que pide la guía y lo que hizo el equipo

| La guía pide | Qué se hizo | Por qué y qué implica |
| --- | --- | --- |
| Problema agroindustrial de Tarija | El eje es un estudiante con sus cuentas desordenadas. El pequeño productor se trata aparte, en la sección 4.4. | Es el problema que el equipo conoce de primera mano. Implica que la relación con el agro es un uso posible, no una función hecha para ese sector. |
| Flutter y Dart | Kotlin y Jetpack Compose. | La app es solo para Android y así usa sus herramientas oficiales, sin una capa intermedia. Se pierde poder compilarla para iPhone. |
| Isolates, Futures y Streams | Corrutinas, funciones `suspend` y Flow. | Son las piezas equivalentes en Kotlin. La sección 6.5 las compara una por una. |
| Active Recall | No existe en la app. | Es una técnica de estudio, para recordar mejor con preguntas. No resuelve nada en una app de gastos. |
| Cámara o micrófono | No se usan. | Ninguna función los necesita, y pedir permisos de más va contra la privacidad. |
| Optimización con R8 | No está activada (`build.gradle.kts`) | El APK publicado funciona sin ella. Pesa más de lo que podría y su código es más fácil de leer por terceros. |
| Flutter DevTools y 60 cuadros por segundo | No hay mediciones guardadas. | Las herramientas serían las de Android. La sección 7.5 deja el espacio y el método, sin cifras inventadas. |

## 4. Planteamiento del problema

### 4.1 El problema: no saber en qué se va el dinero

Un estudiante universitario ya no tiene su dinero en un solo lugar. Lleva algo de efectivo, paga con QR desde una billetera digital, tiene una tarjeta, le prestó a un amigo y le debe a otro. Cada parte tiene su propio saldo y ninguna muestra el total.

A fin de mes la pregunta es siempre la misma: ¿en qué se me fue la plata? Y no hay cómo responderla, porque:

- **El dinero está repartido.** La app del banco no sabe del efectivo, y el efectivo no deja registro.
- **Los gastos son chicos y muchos.** Pasajes, almuerzos y fotocopias no parecen importantes uno por uno, pero sumados sí lo son.
- **Las deudas entre amigos quedan en la memoria** o perdidas en un chat.
- **Anotar cuesta.** Una hoja de cálculo no se abre en la fila de la caja, y una app que exige internet falla cuando no hay señal o datos.

Este planteamiento parte de la experiencia de los integrantes, que son estudiantes. No se hizo una encuesta, así que no se presentan cifras propias sobre cuántas personas lo viven.

### 4.2 Consecuencias

- Se gasta sin darse cuenta de cuánto queda para el resto del mes.
- Se olvidan préstamos y deudas, con los roces que eso trae.
- No hay datos para decidir qué recortar: se recorta a ciegas o no se recorta.
- La información queda en mensajes y papeles sueltos, que no suman ni se pueden buscar.

### 4.3 Qué propone Tuki

Tuki junta todo en un solo lugar. Cada sitio donde hay dinero es una **cuenta**: efectivo, tarjeta, billetera digital o persona. Cada gasto o ingreso es un **movimiento** en una de esas cuentas, con su categoría. Con eso la app calcula tres respuestas: cuánto tengo, cuánto entró y salió este mes, y en qué se fue.

> **Ejemplo ilustrativo.** Una estudiante tiene Bs 200,00 en efectivo. Gasta Bs 15,50 en el almuerzo, recibe Bs 100,00 y luego le devuelven Bs 5,00 del almuerzo, que anota como reembolso. Tuki muestra Bs 289,50 en Efectivo, porque 200,00 − 15,50 + 100,00 + 5,00 = 289,50.

### 4.4 Mirada al agro: el pequeño productor de uva

La guía pide un problema agroindustrial de Tarija. Tuki no nació para ese sector y **no tiene funciones agrícolas**: no maneja lotes, riego, clima ni precios. Aun así, su forma de separar cuentas puede servirle a quien vende una cosecha.

En el Valle Central de Tarija se registraban 1.933 familias productoras de vid, según un dato de 2009, y el 85 % eran pequeños productores con 0,5 a 1 hectárea (Buitrago Soliz, 2014, como se citó en Oliva Oller et al., 2018). Los datos son antiguos y se usan solo para dar una idea del tamaño del grupo.

**Hipótesis del equipo.** Creemos que muchos de esos productores no llevan un registro ordenado de lo que gastan antes de vender. No encontramos una fuente que lo confirme, así que queda como una hipótesis por comprobar en campo.

**Cómo se usaría.** Se crea una cuenta por cosecha con saldo inicial 0. Los costos se anotan como gastos y la venta como ingreso. El saldo de esa cuenta dice cuánto falta por recuperar, si es negativo, o cuánto se ganó, si es positivo.

**Tabla 4.** Ejemplo ilustrativo de una cuenta “Cosecha 2027”

| Movimiento | Tipo | Monto | Saldo de la cuenta |
| --- | --- | --- | --- |
| Crear la cuenta | — | Bs 0,00 | Bs 0,00 |
| Compra de abono | Gasto | Bs 1.200,00 | − Bs 1.200,00 |
| Jornales | Gasto | Bs 2.500,00 | − Bs 3.700,00 |
| Venta de la uva | Ingreso | Bs 6.000,00 | Bs 2.300,00 de ganancia |

Este uso tiene límites que conviene conocer:

- El tipo de cuenta es fijo. No hay un tipo “cosecha”: hay que elegir uno de los cuatro que existen.
- Inicio resume solo el mes actual. Una cosecha dura varios meses, así que se sigue por el saldo de su cuenta.
- Cada movimiento pertenece a una sola cuenta. Si el abono se compró con efectivo y se anota en la cosecha, el saldo de Efectivo no baja solo.
- No se probó con ningún productor.

Lo que sí encaja con el campo es el modo sin conexión: se puede anotar en la parcela y sincronizar al volver a tener señal.

### 4.5 Delimitación

- **Para quién:** personas que manejan sus propias cuentas en bolivianos, empezando por estudiantes universitarios.
- **Dónde:** celulares con Android 8 o superior.
- **Moneda:** solo bolivianos.
- **Fuera del alcance de esta versión:** conexión con bancos, traslados entre cuentas, presupuestos, movimientos que se repiten, varias personas en un mismo espacio de datos, versión para iPhone y funciones agrícolas.

### 4.6 Justificación: ODS y emprendedurismo responsable

Los Objetivos de Desarrollo Sostenible (ODS) son metas acordadas por los países de las Naciones Unidas. La guía pide dos. Lo que sigue explica la relación posible; el proyecto **no midió impacto** en ninguno.

**Tabla 5.** Relación del proyecto con los ODS

| Objetivo | Metas relacionadas | Relación con Tuki |
| --- | --- | --- |
| ODS 8: trabajo decente y crecimiento económico | 8.3 fomentar el emprendimiento y las microempresas; 8.10 ampliar el acceso a servicios financieros (Naciones Unidas, s.f.-a) | Quien separa el dinero de su actividad del personal puede saber si gana o pierde. Es un paso previo a formalizar o pedir un crédito. |
| ODS 9: industria, innovación e infraestructura | 9.3 acercar servicios financieros a pequeñas empresas; 9.c ampliar el acceso a la tecnología (Naciones Unidas, s.f.-b) | La app es gratuita, su código es público y sirve en lugares con mala señal y en celulares desde Android 8. |

**Emprendedurismo responsable.** En este proyecto significa tres cosas concretas: no pedir más permisos que los de red, separar los datos de cada usuario y decir con claridad lo que la app todavía no hace.

## 5. Objetivos

### 5.1 Objetivo general

Desarrollar una aplicación Android que permita a una persona registrar sus gastos e ingresos en todas sus cuentas y saber cuánto tiene y en qué gasta, con o sin conexión a internet.

### 5.2 Objetivos específicos

**Tabla 6.** Objetivos específicos y etapa de la guía

| N.º | Objetivo específico | Etapa de la guía |
| --- | --- | --- |
| OE1 | Diseñar las pantallas y las clases de datos de cuentas, categorías y movimientos, con el dinero en centavos enteros. | Diseño y clases POCO |
| OE2 | Guardar los datos en una base local que permita crear, ver, editar y eliminar sin internet. | Base de datos local y CRUD |
| OE3 | Organizar cada función en dominio, datos e interfaz, con un flujo de datos en un solo sentido. | UDF y Clean Architecture |
| OE4 | Ejecutar el acceso a datos y la red sin bloquear la pantalla, y controlar los errores sin que la app se cierre. | Concurrencia |
| OE5 | Sincronizar los cambios con un servidor propio que separe los datos de cada usuario. | Agregado por el equipo |
| OE6 | Publicar un APK firmado, con pruebas automáticas y sin secretos en el repositorio. | Empaquetado |

El cumplimiento de cada uno se evalúa en la sección 8.1. **CRUD** son las cuatro operaciones básicas sobre un dato: crear, leer, actualizar y eliminar.

## 6. Descripción técnica del software

Esta sección va de afuera hacia adentro: qué hace la app, con qué está hecha, cómo guarda los datos, cómo se organiza el código, cómo evita trabarse y cómo se entrega.

### 6.1 Especificación de requerimientos

#### Requerimientos funcionales

Un requerimiento funcional (RF) es algo que la app debe poder hacer. Todos los de la tabla están implementados en la versión 0.2.0.

**Tabla 7.** Requerimientos funcionales

| Código | La persona puede… | Dónde está en el código |
| --- | --- | --- |
| RF-01 | Crear una cuenta de usuario con nombre, correo y contraseña de 8 caracteres o más. | `RegisterUseCase.kt`, `RegisterValidator.kt` |
| RF-02 | Entrar con correo, con Google o con GitHub. | `LoginUseCase.kt`, `GoogleIdTokenClient.kt`, `GitHubOAuthClient.kt` |
| RF-03 | Cerrar sesión, con un aviso si hay cambios sin subir. | `LogoutUseCase.kt`, `MoreScreen.kt` |
| RF-04 | Crear, ver, editar y archivar cuentas de dinero. | `OfflineFirstAccounts.kt` |
| RF-05 | Clasificar cada cuenta como efectivo, tarjeta, billetera digital o persona. | `AccountKind.kt` |
| RF-06 | Decidir si una cuenta suma o no al balance total. | `NewAccountViewModel.kt`, `EditAccountViewModel.kt` |
| RF-07 | Crear, ver, editar y eliminar categorías de gasto y de ingreso. | `OfflineFirstCategories.kt` |
| RF-08 | Registrar un gasto o un ingreso con monto, cuenta, categoría, fecha y nota opcional. | `SaveMovementUseCase.kt`, `MovementFormScreen.kt` |
| RF-09 | Marcar un reembolso (de un gasto) o una devolución (de un ingreso). | `MovementFormUiState.kt` |
| RF-10 | Ver el detalle, editar y eliminar un movimiento, y deshacer si lo eliminó deslizando. | `OfflineFirstMovements.kt`, `MovementsViewModel.kt` |
| RF-11 | Ver los movimientos de un mes en lista o calendario, buscarlos y filtrarlos. | `MonthOverview.kt`, `CalendarMonth.kt`, `MovementSearch.kt` |
| RF-12 | Ver en Inicio el balance total, el resumen del mes, el gráfico por categoría y los últimos cinco movimientos. | `OfflineFirstHome.kt`, `Dashboard.kt` |
| RF-13 | Usar todo lo anterior sin internet, después de haber entrado una vez. | `TukiDatabase.kt` |
| RF-14 | Subir sus cambios y traer los del servidor con “Sincronizar ahora”. | `SyncCoordinator.kt` |
| RF-15 | Corregir o descartar un cambio que el servidor no aceptó. | `RejectedChanges.kt`, `MoreRejectedCard.kt` |
| RF-16 | Ver su perfil: nombre, correo y plan. | `ProfileScreen.kt` |

#### Requerimientos no funcionales

Un requerimiento no funcional (RNF) dice cómo debe comportarse la app, no qué hace.

**Tabla 8.** Requerimientos no funcionales

| Código | Requerimiento | Cómo se cumple | Estado |
| --- | --- | --- | --- |
| RNF-01 | Compatibilidad | Funciona desde Android 8 (`minSdk = 26`). | Configurado; probado en un POCO X5 5G con Android 14 |
| RNF-02 | Exactitud del dinero | Centavos enteros (`Long` y `long`) en la app, la red y la base. Nunca decimales. | Cumplido |
| RNF-03 | Disponibilidad sin red | Las pantallas leen y guardan en la base local. | Cumplido, probado en modo avión (sección 7.3) |
| RNF-04 | Separación de datos | Cada consulta del servidor se filtra por el usuario de la sesión. | Cumplido, con prueba automática |
| RNF-05 | Seguridad de acceso | Contraseñas guardadas como hash, sesión con token de 7 días y conexión HTTPS en la versión publicada. | Cumplido |
| RNF-06 | Errores comprensibles | Cada error técnico se traduce a un mensaje en español. | Cumplido |
| RNF-07 | Uso sencillo | Teclado propio para el monto, fecha de hoy y cuenta de efectivo ya elegidas. | Cumplido |
| RNF-08 | Tema claro y oscuro | Sigue el tema del celular; los colores están en `TukiColors.kt`. | Cumplido |
| RNF-09 | Fluidez de 60 cuadros por segundo | Animaciones cortas y acceso a datos fuera del hilo de la pantalla. | **[COMPLETAR: medición]** |

#### Casos de uso

Un caso de uso es algo que la persona logra con la app, como “Crear una cuenta”. Va un diagrama por caso, según la [Guía de diagramas](../../diagramas/guia-de-diagramas.md). Los hace cada integrante:

- Autenticación: **[PENDIENTE: diagramas y responsable]**
- Cuentas: **[PENDIENTE: diagramas y responsable]**
- Categorías: **[PENDIENTE: diagramas y responsable]**
- Movimientos: **[PENDIENTE: diagramas y responsable]**
- Inicio: **[PENDIENTE: diagramas y responsable]**

#### La app, pantalla por pantalla

La app tiene cuatro secciones en la barra inferior: Inicio, Movimientos, Cuentas y Más. El recorrido entre pantallas está definido en `TukiNavHost.kt`. Las capturas son de la versión 0.2.0 publicada, en un celular real, con datos de prueba y los correos tapados.

**Bienvenida y acceso.** Sin sesión se ve la bienvenida, con los botones de Google, GitHub y correo. Con correo se puede entrar o crear una cuenta. La contraseña no se guarda nunca en el celular: solo el token que devuelve el servidor (`SharedPreferencesSessionStorage.kt`).

| Captura 1. Bienvenida | Captura 2. Entrar con correo | Captura 3. Crear un usuario |
| :---: | :---: | :---: |
| <img src="./capturas/01-bienvenida.webp" width="230" alt="Bienvenida"> | <img src="./capturas/02-acceso-con-correo.webp" width="230" alt="Entrar con correo"> | <img src="./capturas/03-crear-usuario.webp" width="230" alt="Crear un usuario"> |

**Inicio.** Muestra el balance total, los ingresos y gastos del mes, un gráfico por categoría, qué parte del ingreso ya se gastó y los últimos cinco movimientos. Se actualiza solo cuando cambia un dato. Resume siempre el **mes actual**; para ver otros meses está Movimientos.

| Captura 4. Inicio de un usuario nuevo | Captura 5. Gráfico de gastos | Captura 6. Gráfico de ingresos | Captura 7. La misma pantalla en tema claro |
| :---: | :---: | :---: | :---: |
| <img src="./capturas/04-inicio-vacio.webp" width="230" alt="Inicio de un usuario nuevo"> | <img src="./capturas/05-inicio-gastos.webp" width="230" alt="Gráfico de gastos"> | <img src="./capturas/06-inicio-ingresos.webp" width="230" alt="Gráfico de ingresos"> | <img src="./capturas/07-inicio-tema-claro.webp" width="230" alt="La misma pantalla en tema claro"> |

En la captura 5, los ingresos del mes suman Bs 1.380,00 y los gastos Bs 339,50. Por eso dice “Gastado del ingreso · 25%”: 339,50 ÷ 1.380,00 = 24,6 %, redondeado.

**Movimientos.** Muestra un mes completo, agrupado por día, con su resumen y la comparación de gastos con el mes anterior. Se puede:

- cambiar entre lista y calendario, donde cada día lleva un punto rojo si hubo gastos y uno verde si hubo ingresos;
- buscar por nota o categoría en todos los meses, sin importar tildes ni mayúsculas;
- filtrar por tipo, por cuenta y por una o varias categorías;
- deslizar una fila a la derecha para editarla o a la izquierda para eliminarla, con la opción “Deshacer”.

| Captura 14. Lista del mes | Captura 15. Calendario | Captura 16. Filtros | Captura 17. Buscador |
| :---: | :---: | :---: | :---: |
| <img src="./capturas/14-movimientos-lista.webp" width="230" alt="Lista del mes"> | <img src="./capturas/15-movimientos-calendario.webp" width="230" alt="Calendario"> | <img src="./capturas/16-filtros.webp" width="230" alt="Filtros"> | <img src="./capturas/17-busqueda.webp" width="230" alt="Buscador"> |

| Captura 18. Detalle de un movimiento | Captura 19. Editar: descuenta primero el monto anterior | Captura 20. Eliminar deslizando, con Deshacer |
| :---: | :---: | :---: |
| <img src="./capturas/18-detalle-movimiento.webp" width="230" alt="Detalle de un movimiento"> | <img src="./capturas/19-editar-movimiento.webp" width="230" alt="Editar: descuenta primero el monto anterior"> | <img src="./capturas/20-eliminar-y-deshacer.webp" width="230" alt="Eliminar deslizando, con Deshacer"> |

**Registrar un movimiento.** El botón + pregunta si es gasto o ingreso y abre el formulario. Ya vienen elegidas la fecha de hoy y la primera cuenta de efectivo. Mientras se escribe el monto, se ve cómo quedará el saldo. No se aceptan un monto de 0, una fecha futura ni una nota de más de 100 letras.

| Captura 8. Elegir gasto o ingreso | Captura 9. Registrar un gasto | Captura 10. Registrar un ingreso |
| :---: | :---: | :---: |
| <img src="./capturas/08-gasto-o-ingreso.webp" width="230" alt="Elegir gasto o ingreso"> | <img src="./capturas/09-registrar-gasto.webp" width="230" alt="Registrar un gasto"> | <img src="./capturas/10-registrar-ingreso.webp" width="230" alt="Registrar un ingreso"> |

| Captura 11. Elegir la cuenta | Captura 12. Un reembolso suma en vez de restar | Captura 13. Error: falta el monto |
| :---: | :---: | :---: |
| <img src="./capturas/11-elegir-cuenta.webp" width="230" alt="Elegir la cuenta"> | <img src="./capturas/12-reembolso.webp" width="230" alt="Un reembolso suma en vez de restar"> | <img src="./capturas/13-error-monto-en-cero.webp" width="230" alt="Error: falta el monto"> |

**Cuentas.** Lista las cuentas por tipo, con su saldo. En las de personas dice “Te debe” o “Le debes”. Al tocar una se abren sus movimientos. Una cuenta no se elimina: se **archiva**. Deja de verse y de sumar, y sus movimientos ya no salen en la lista ni en el resumen, pero siguen guardados.

| Captura 24. Cuentas por tipo, con su saldo | Captura 25. Billetera en negativo y una deuda | Captura 26. Movimientos de una cuenta |
| :---: | :---: | :---: |
| <img src="./capturas/24-cuentas.webp" width="230" alt="Cuentas por tipo, con su saldo"> | <img src="./capturas/25-cuentas-personas.webp" width="230" alt="Billetera en negativo y una deuda"> | <img src="./capturas/26-movimientos-de-una-cuenta.webp" width="230" alt="Movimientos de una cuenta"> |

| Captura 21. Crear una cuenta | Captura 22. Error: nombre repetido | Captura 23. Una persona que debe dinero |
| :---: | :---: | :---: |
| <img src="./capturas/21-nueva-cuenta.webp" width="230" alt="Crear una cuenta"> | <img src="./capturas/22-error-nombre-repetido.webp" width="230" alt="Error: nombre repetido"> | <img src="./capturas/23-cuenta-persona.webp" width="230" alt="Una persona que debe dinero"> |

Los saldos de las capturas 24 y 25 suman el balance total: 77,50 + 0,00 + 1.490,00 − 19,00 + 40,00 = Bs 1.588,50. La billetera está en negativo porque se gastó más de lo que había: la app lo muestra en rojo, pero **no lo impide ni avisa** al registrar.

**Más.** Reúne la sincronización, los cambios rechazados, las categorías, el perfil y el cierre de sesión. También muestra opciones marcadas como “Próximamente” (presupuestos, atajos, marcadores, tipos de cuenta, seguridad y ayuda) que **todavía no existen**.

| Captura 30. Más | Captura 34. Perfil y ajustes | Captura 33. Aviso al cerrar sesión con cambios sin subir |
| :---: | :---: | :---: |
| <img src="./capturas/30-mas.webp" width="230" alt="Más"> | <img src="./capturas/34-perfil.webp" width="230" alt="Perfil y ajustes"> | <img src="./capturas/33-aviso-cerrar-sesion.webp" width="230" alt="Aviso al cerrar sesión con cambios sin subir"> |

| Captura 27. Mis categorías | Captura 28. Crear una categoría | Captura 29. Una categoría con movimientos no se elimina |
| :---: | :---: | :---: |
| <img src="./capturas/27-categorias.webp" width="230" alt="Mis categorías"> | <img src="./capturas/28-nueva-categoria.webp" width="230" alt="Crear una categoría"> | <img src="./capturas/29-categoria-en-uso.webp" width="230" alt="Una categoría con movimientos no se elimina"> |

> **Una limitación que conviene saber explicar.** No hay traslados entre cuentas. Sacar Bs 100 del cajero se anota como un gasto en la tarjeta y un ingreso en efectivo. El balance total queda bien, pero los ingresos y los gastos del mes suben Bs 100 cada uno. Lo mismo pasa cuando un amigo paga lo que debía. Está entre las mejoras de la sección 8.3.

### 6.2 Tecnologías y marco de desarrollo

#### Por qué Kotlin y no Flutter

Flutter permite escribir una sola app, en lenguaje Dart, para Android y iPhone. Tuki se hizo con **Kotlin**, el lenguaje que Google recomienda para Android, y **Jetpack Compose**, su herramienta para armar pantallas. La razón principal es que la app apunta solo a Android, donde está la gran mayoría de los usuarios del país, y así se usan directamente las piezas oficiales: Room para la base local, Credential Manager para Google y Navigation para las pantallas.

Compose es **declarativo**, igual que Flutter: el código describe cómo se ve la pantalla para cada estado y la herramienta la redibuja cuando el estado cambia. El costo de la decisión es claro: para tener una versión de iPhone habría que escribirla aparte.

#### Librerías de la app

Todas se usan sin pagar licencia. Las versiones salen de `gradle/libs.versions.toml`.

**Tabla 9.** Tecnologías de la app Android

| Tecnología | Versión | Para qué se usa |
| --- | --- | --- |
| Kotlin | 2.5.0 | Lenguaje de toda la app |
| Jetpack Compose y Material 3 | BOM 2026.09.00 | Dibujar las pantallas |
| Navigation Compose | 2.10.2 | Pasar de una pantalla a otra |
| ViewModel (Lifecycle) | 2.10.0 | Conservar el estado de la pantalla, por ejemplo al girar el celular |
| Room | 2.8.5 | Base de datos local, sobre SQLite |
| Koin | 4.2.2 | Entregar a cada clase lo que necesita (inyección de dependencias) |
| Retrofit y OkHttp | 3.0.0 y 5.5.1 | Hablar con el servidor por internet |
| kotlinx.serialization | 1.13.0 | Convertir objetos a JSON, el formato de texto que viaja por la red, y al revés |
| Credential Manager | 1.6.0 | Entrar con Google |
| JUnit y Robolectric | 4.13.2 y 4.16.1 | Pruebas automáticas sin celular |
| Spotless con ktlint | 8.12.0 y 1.8.0 | Mantener el mismo formato de código |

#### Librerías del servidor

Las versiones salen de `backend/Directory.Packages.props`.

**Tabla 10.** Tecnologías del servidor

| Tecnología | Versión | Para qué se usa |
| --- | --- | --- |
| .NET y ASP.NET Core | 10 | Lenguaje C# y servicios web |
| YARP | 2.3.0 | Reparte las peticiones desde el Gateway |
| Entity Framework Core | 10.0.16 | Leer y guardar en la base usando clases de C# |
| PostgreSQL | 18 en producción, 17 en pruebas | Base de datos del servidor |
| Google.Apis.Auth | 1.80.0 | Comprobar que un ingreso con Google es auténtico |
| xUnit y Testcontainers | 2.9.3 y 4.17.0 | Pruebas con una base PostgreSQL real y temporal |
| NetArchTest | 1.3.2 | Prueba que vigila la separación entre capas |

#### Cómo se conectan las partes

La app nunca habla directo con la base del servidor. Habla con una única puerta, el **Gateway**, que revisa la sesión y pasa cada pedido al servicio que corresponde. La Figura 1 es el diagrama de despliegue: muestra dónde corre cada pieza y cómo se comunican.

![Diagrama de despliegue de Tuki](./imagenes/despliegue.png)

**Figura 1.** Diagrama de despliegue. Fuente: [despliegue.puml](../../diagramas/despliegue/despliegue.puml), a partir de `render.yaml` y `backend/README.md`.

- **Tuki.Gateway:** entrada única. Sin sesión solo deja pasar `/health` y `/auth`.
- **Tuki.Identity:** registra usuarios, comprueba contraseñas y entrega el token de sesión.
- **Tuki.Finance:** cuentas, categorías, movimientos, resúmenes y sincronización.
- **PostgreSQL:** una sola base con dos zonas separadas, llamadas esquemas: `identity` y `finance`.

Están desplegados en **Render**, un servicio en la nube, con el plan gratuito. Ese plan tiene dos límites: los servicios se duermen tras 15 minutos sin uso y tardan cerca de un minuto en despertar, y la base gratuita vence a los 30 días, hacia el 19 de enero de 2027 (`backend/README.md`).

### 6.3 Diseño de datos y clases

#### Clases POCO

**POCO** significa *Plain Old CLR Object*: una clase simple que solo guarda datos, sin depender de la base ni de la pantalla. En el servidor son las clases de `Models/`, como `Account` y `Movement`. En Kotlin el equivalente es la `data class`. Esta es la de un movimiento en la app (`Movement.kt`):

```kotlin
data class Movement(
    val id: String,
    val type: MovementType,       // EXPENSE (gasto) o INCOME (ingreso)
    val amountCents: Long,        // en centavos: Bs 15,50 es 1550
    val date: LocalDate,          // un día, sin hora
    val note: String?,            // el signo ? indica que puede faltar
    val accountId: String,
    val accountName: String,
    val categoryId: String,
    val categoryName: String,
    val categoryIcon: String,
) {
    // Efecto en el saldo: positivo si entra dinero y negativo si sale.
    val balanceEffectCents: Long get() = balanceEffect(type, amountCents)
}
```

#### Modelo de datos del servidor

Las Figuras 2 y 3 son el modelo físico: las tablas del servidor, sus columnas y cómo se conectan. Está escrito en **DBML**, un lenguaje para describir bases de datos con texto, y usa los tipos de C#. Cómo leerlo:

- La columna en **negrita** es la clave primaria, el dato que identifica cada fila.
- **(!)** marca una columna obligatoria.
- Cada flecha es una clave foránea: une muchas filas (*) con una sola (1). Por ejemplo, una cuenta tiene muchos movimientos.

![Tablas de Identity](./imagenes/identity.png)

**Figura 2.** Tablas de Identity: usuarios y sus espacios de datos. Fuente: [identity.dbml](../../diagramas/base-de-datos/identity.dbml), a partir de `IdentityContext.cs`.

![Tablas de Finance](./imagenes/finance.png)

**Figura 3.** Tablas de Finance: cuentas, categorías y movimientos. Fuente: [finance.dbml](../../diagramas/base-de-datos/finance.dbml), a partir de `FinanceContext.cs`.

Las tablas de Finance no tienen una clave foránea hacia `Tenants`, porque esa tabla es de otro servicio. `AccountKind` y `MovementType` no son tablas: son listas de valores permitidos, y se guardan como texto.

Reglas que cuida la propia base de datos:

- Dos cuentas activas del mismo usuario no pueden llamarse igual, sin distinguir mayúsculas. Una archivada deja libre su nombre.
- Dos categorías del mismo tipo no repiten nombre. “Otros” puede estar en gastos y en ingresos.
- No se puede borrar una cuenta ni una categoría que tenga movimientos.

**Tenant.** Es el espacio de datos de una persona. Al registrarse se crea uno. Cada fila de Finance lleva su `TenantId`, y el servidor lo toma del token de sesión, nunca de lo que mande la app. Entity Framework agrega ese filtro solo en cada consulta (Microsoft, s.f.), de modo que nadie lo puede olvidar al programar. Pedir un dato ajeno responde “no existe”.

#### Persistencia local: por qué Room

**Persistencia** es que los datos sigan ahí al cerrar la app o apagar el celular. Tuki usa **Room**, la librería oficial de Android para guardar datos en SQLite, una base que vive en un archivo dentro del celular (Android Developers, 2026e). Se eligió porque:

- revisa las consultas al compilar, así un error se descubre antes de instalar la app;
- avisa cuando una tabla cambia, y la pantalla se actualiza sola;
- permite **transacciones**: varios cambios que se guardan todos o no se guarda ninguno;
- permite cambiar las tablas en una versión nueva sin perder los datos, con una **migración**.

La base local se llama `tuki_offline.db`, va por la versión 2 y tiene siete tablas (`TukiEntities.kt`):

- **Copia de los datos:** `accounts`, `categories`, `movements` y `profile`.
- **Control de la sincronización:** `pending_operations` (cambios por subir), `rejected_operations` (cambios que el servidor no aceptó) y `sync_meta` (datos de la última sincronización).

La copia local repite el nombre de la cuenta y de la categoría dentro de cada movimiento. Así la lista se dibuja sin unir tablas. A cambio, al renombrar una cuenta hay que actualizar también sus movimientos, y eso lo hace `updateAccountSnapshot`. Las relaciones entre tablas se respetan desde el código: Room no declara claves foráneas en estas tablas.

La versión 2 agregó `rejected_operations`. La migración `MIGRATION_1_2` crea esa tabla sin tocar las demás, porque podía haber cambios sin subir.

#### El dinero en centavos

Las computadoras no representan con exactitud muchos decimales: con números decimales comunes, 0,1 + 0,2 da 0,30000000000000004. En una app de dinero ese error se acumula. Por eso Tuki guarda **centavos enteros**: Bs 15,50 es `1550`. La coma aparece solo al mostrar el número (`MoneyCents.kt`) y al leer lo que se escribe (`AmountInput.kt`). El tope por monto es Bs 99.999.999,99.

#### El saldo se calcula, no se guarda

No hay una columna “saldo”. El saldo de una cuenta es su saldo inicial más sus ingresos y menos sus gastos (`LocalBalances.kt`). Si se guardara aparte, un error al editar o eliminar lo dejaría descuadrado para siempre.

**Tabla 11.** Cálculo del ejemplo de la sección 4.3, en centavos

| Movimiento | Monto guardado | Efecto en el saldo | Saldo |
| --- | --- | --- | --- |
| Saldo inicial | — | — | 20000 |
| Gasto: almuerzo | 1550 | − 1550 | 18450 |
| Ingreso | 10000 | + 10000 | 28450 |
| Gasto con reembolso | −500 | + 500 | 28950 (Bs 289,50) |

Un reembolso es un gasto con monto negativo. Al restar un número negativo, el saldo sube. En las cuentas de personas, un saldo positivo es lo que esa persona debe y uno negativo es lo que se le debe.

### 6.4 Arquitectura del sistema

#### Clean Architecture: tres capas por función

**Clean Architecture** (arquitectura limpia) separa el código en capas para que las reglas del negocio no dependan de detalles como la base de datos o la pantalla (Martin, 2012). La guía oficial de Android propone una separación parecida entre interfaz, dominio y datos (Android Developers, 2026c).

En Tuki cada función (acceso, inicio, movimientos, cuentas, categorías y más) tiene su carpeta con tres subcarpetas:

```text
android/app/src/main/kotlin/bo/tuki/app/
├── core/                 piezas comunes
│   ├── designsystem/     colores, tipografía y componentes
│   ├── navigation/       mapa de pantallas
│   ├── network/          conexión y sesión
│   └── offline/          Room y sincronización
└── feature/
    ├── accounts/   auth/   categories/   home/   more/
    └── movements/
        ├── domain/       reglas: qué es un movimiento y cuándo es válido
        ├── data/         de dónde salen y dónde se guardan los datos
        └── ui/           pantallas y ViewModel (la "presentation" de la guía)
```

- **domain** es Kotlin puro. Ningún archivo de esa capa usa clases de Android, Room ni Retrofit.
- **data** cumple lo que domain pide. `MovementsRepository` es una interfaz, es decir, una lista de lo que se necesita; `OfflineFirstMovements` es quien lo hace con Room.
- **ui** muestra y recibe toques. No sabe si el dato vino del celular o del servidor.

La ventaja se vio en la práctica: las primeras versiones de cuentas, categorías e Inicio leían del servidor. Al agregar el modo sin conexión se escribieron repositorios nuevos que cumplen la misma interfaz, y se cambió en Koin cuál se entrega. Las pantallas siguieron usando las mismas interfaces.

**Dónde no se cumple del todo.** En Inicio y en la lista de Movimientos, el ViewModel usa el repositorio directamente, sin un caso de uso en medio, porque solo leería y devolvería lo mismo. En el acceso, algunas pantallas usan clases de `data` para abrir Google y GitHub, porque ese paso necesita la pantalla de Android. Son atajos conocidos, no la regla general.

#### UDF: los datos van en un solo sentido

**UDF** (*unidirectional data flow*, flujo unidireccional) significa que la pantalla avisa lo que hizo la persona y recibe de vuelta un estado ya listo para dibujar. Nunca cambia los datos por su cuenta. Así se guarda un movimiento:

1. La persona toca Guardar y la pantalla llama a `onSave()`.
2. El **ViewModel** revisa si falta algo. Si falta, cambia el estado y la pantalla muestra el aviso.
3. El **caso de uso** `SaveMovementUseCase` aplica las reglas: monto distinto de 0, nota corta y fecha no futura.
4. El **repositorio** guarda el movimiento y el cambio pendiente en Room.
5. Room avisa que la tabla cambió. Las pantallas que la observan, como Movimientos e Inicio, reciben el estado nuevo y se redibujan.

El estado de cada pantalla es un solo objeto, por ejemplo `MovementFormUiState`, publicado en un **StateFlow**: un valor que se puede observar y que siempre tiene un dato actual (Android Developers, 2026g).

**¿Es MVI?** Se parece. MVI exige que cada acción sea un objeto llamado *intent*. Tuki usa funciones del ViewModel, como `onSave()` o `onAccountSelected()`. El nombre correcto para lo que hay es **MVVM con flujo unidireccional**.

#### Inyección de dependencias con Koin

Una clase no crea lo que necesita: lo pide en su constructor y **Koin** se lo entrega. Cada función declara sus piezas en un módulo, como `MovementsModule.kt`, y `TukiApplication.kt` los carga al abrir la app. Gracias a eso, en las pruebas se entrega un servidor falso en lugar del real.

#### Capas del servidor

Identity y Finance usan la misma idea con cuatro capas: `Domain` (reglas), `Application` (casos de uso), `Infrastructure` (base de datos y seguridad) y `Api` (lo que se expone por internet). Las capas se distinguen por el espacio de nombres de cada clase. La prueba `LayerDependencyTests.cs` falla si una capa usa otra que no le corresponde.

#### Módulo Active Recall

No se integró. Active Recall es una técnica para memorizar respondiendo preguntas, y no tiene relación con registrar gastos. Agregarlo solo para cumplir habría sumado código sin uso real. Se declara como requisito no cubierto.

#### Modo sin conexión y sincronización

Es la parte más importante del proyecto. La regla es: **la pantalla siempre lee y escribe en el celular; el servidor se entera después**.

La Figura 4 muestra el recorrido completo de un gasto.

![Diagrama de secuencia “Registrar un movimiento”](./imagenes/registrar-un-movimiento.png)

**Figura 4.** Secuencia “Registrar un movimiento”, de Marcelo Llanos. Fuente: [registrar-un-movimiento.puml](../../diagramas/secuencia/registrar-un-movimiento.puml).

Los demás diagramas de secuencia los hace cada integrante:

- Iniciar sesión: **[PENDIENTE: diagrama y responsable]**
- Validación del token en el Gateway: **[PENDIENTE: diagrama y responsable]**
- Crear una cuenta: **[PENDIENTE: diagrama y responsable]**
- Aislamiento por tenant: **[PENDIENTE: diagrama y responsable]**

**Guardar.** El dato y su cambio pendiente se guardan en la misma transacción. Si se guardaran por separado, una descarga que llegara justo en medio borraría el dato sin saber que faltaba subirlo. Este es el corazón de `SyncCoordinator.enqueue`:

```kotlin
database.withTransaction {
    change()                      // 1. guarda el dato en su tabla
    pendingDao.enqueue(           // 2. anota el cambio en la cola
        PendingOperationEntity(operationId = operation.operationId, ...)
    )
}                                 // se guardan los dos o ninguno
```

**Sincronizar.** Al tocar “Sincronizar ahora” ocurre esto:

1. Si no hay red o la sesión venció, se avisa y no se toca nada.
2. La app envía todos los pendientes juntos a `POST /api/v1/sync`, en el orden en que se hicieron.
3. El servidor aplica uno por uno y responde el resultado de cada uno, más una copia completa y actual de los datos.
4. La app quita de la cola lo enviado, guarda aparte lo rechazado y reemplaza su copia local. Si mientras tanto se anotó algo nuevo, no reemplaza nada hasta la próxima vez.

Si no hay pendientes, el mismo botón solo descarga. Eso también pasa solo al abrir la app con la sesión iniciada. **Subir**, en cambio, siempre lo decide la persona.

**¿Y si se envía dos veces?** Puede pasar que el servidor guarde los cambios pero la respuesta se pierda. La app los envía de nuevo y no se duplican, porque el identificador de cada dato lo crea el celular: si el servidor ya tiene ese identificador, responde “aplicado”. A esto se le llama operación **idempotente**.

**Cambios rechazados.** El servidor puede no aceptar algo, por ejemplo una cuenta con un nombre que ya se usó desde otro celular. Ese cambio aparece en Más, bajo “No se pudieron subir”, con el motivo. Se puede corregir o descartar.

**Tabla 12.** Estados del indicador de sincronización (`SyncStatus.kt`)

| Lo que se ve | Qué significa |
| --- | --- |
| Al día | Hay red y no queda nada por subir |
| Sin red | No hay conexión y no hay nada por subir; todo se sigue guardando en el celular |
| 3 pend. | Hay cambios por subir; el número varía. El punto es naranja con red y gris sin red |
| Sinc. | La sincronización está en curso |
| Vencida | La sesión de 7 días terminó. Los cambios se conservan y se suben al entrar de nuevo con el mismo usuario |
| Error o Revisar | Falló la sincronización o hay cambios rechazados |

| Captura 31. Cambios pendientes | Captura 32. Sincronizando |
| :---: | :---: |
| <img src="./capturas/31-cambios-pendientes.webp" width="230" alt="Cambios pendientes"> | <img src="./capturas/32-sincronizando.webp" width="230" alt="Sincronizando"> |

**Límites de este diseño.**

- Si el mismo dato se edita en dos celulares, vale el último que se sincronice. El servidor no compara fechas ni avisa del choque.
- Cada sincronización trae todos los datos, no solo los nuevos. Con años de movimientos sería más lenta.
- Al cerrar sesión se borra la copia local, con aviso previo si hay cambios sin subir.

### 6.5 Concurrencia, errores y hardware

#### Concurrencia

Un celular dibuja la pantalla desde un solo **hilo**, es decir, una fila de tareas. Si ahí se espera al servidor, la pantalla se congela. La solución es hacer ese trabajo aparte. En Kotlin se usan **corrutinas**: tareas que pueden pausarse sin bloquear el hilo y seguir cuando el dato llega (Android Developers, 2026d).

**Tabla 13.** Equivalencias entre lo que pide la guía y lo que usa Tuki

| En Flutter | En Kotlin | Dónde se ve en Tuki |
| --- | --- | --- |
| `Future`: un resultado que llegará después | Función `suspend` | `MovementsRepository.create()`, `SyncCoordinator.syncNow()` |
| `Stream`: varios valores en el tiempo | `Flow` y `StateFlow` | `MovementDao.observeBetween()` y el `uiState` de cada pantalla |
| `Isolate`: trabajo fuera del hilo principal | `Dispatchers.IO` | `withContext(Dispatchers.IO)` en los repositorios y en `SyncCoordinator` |

**La diferencia importante.** Un Isolate no comparte memoria con los demás (Flutter, 2026). Los hilos de Kotlin sí la comparten, así que dos tareas podrían pisarse. Tuki lo evita de tres maneras:

- **Mutex.** `syncMutex` es un candado: solo una sincronización a la vez.
- **Transacciones de Room.** Los cambios relacionados se guardan juntos.
- **Estados que no se modifican.** Cada cambio crea un `UiState` nuevo en lugar de alterar el anterior.

Las tareas de una pantalla corren en `viewModelScope`: si la pantalla se cierra, se cancelan solas. Al cambiar rápido de mes, `flatMapLatest` abandona la consulta anterior y solo muestra la última.

**Procesamiento por lotes.** La sincronización envía todos los pendientes en un solo pedido. El servidor los aplica uno por uno, así un cambio rechazado no frena a los demás. La app guarda la copia que recibe en una sola transacción. No se probó con lotes grandes.

#### Control de errores

La regla del equipo es que un error se traduce a un mensaje claro y nunca cierra la app ni borra lo escrito. El servidor responde los errores con un formato estándar, Problem Details (Nottingham et al., 2023), y un `code` fijo. La app convierte ese código en su propio texto.

**Tabla 14.** Errores que la app controla

| Situación | Qué ve la persona | Dónde se controla |
| --- | --- | --- |
| Monto en 0 | “Escribe un monto mayor que 0.” | `MovementFormUiState.kt` |
| Fecha futura | “La fecha no puede ser futura.” | `SaveMovementUseCase.kt` |
| Nombre de cuenta repetido | “Ya existe una cuenta con ese nombre.” | `OfflineFirstAccounts.kt` |
| Eliminar una categoría en uso | “No se puede eliminar porque tiene 2 movimientos asociados.” | `OfflineFirstCategories.kt` |
| Contraseña incorrecta | Un aviso que no revela si el correo existe | `LoginUseCase.cs` |
| Sin internet al sincronizar | “Esperando conexión”; los cambios siguen en la cola | `SyncCoordinator.kt` |
| Sesión vencida | “Tus cambios locales siguen guardados. Inicia sesión para subirlos.” | `SessionManager.kt` |
| Servidor apagado o dormido | “El servidor no responde ahora. Intenta de nuevo.” | `AuthRepositoryImpl.kt` |
| Cambio rechazado | Tarjeta “No se pudieron subir”, con el motivo | `MoreRejectedCard.kt` |

Las reglas se revisan dos veces. La app lo hace para avisar al momento, incluso sin red. El servidor lo repite porque no puede confiar en lo que le llega.

#### Hardware y permisos

Tuki no usa cámara, micrófono, ubicación ni contactos. En `AndroidManifest.xml` declara dos permisos:

- `INTERNET`, para sincronizar.
- `ACCESS_NETWORK_STATE`, para saber si hay red y mostrar el indicador.

Android los concede al instalar, sin preguntar. Por eso la app no muestra ningún aviso de permisos ni tiene que manejar un rechazo. Si se revisa el APK, aparecen también `USE_BIOMETRIC` y `USE_FINGERPRINT`: los agrega una librería de Android (`androidx.biometric`) al compilar. Tuki no usa la huella.

`ConnectivityObserver.kt` escucha los cambios de red. Al activar el modo avión, Android sigue informando la red como activa por unos milisegundos; el código toma en cuenta el aviso de pérdida y no vuelve a preguntar, para mostrar “Sin red” al instante.

### 6.6 Empaquetado y seguridad

#### Del código al celular

Cada cambio va en su propia rama y entra con un **pull request** (PR), una propuesta que otra persona revisa. Al abrirlo, GitHub corre el **CI**, una revisión automática: busca secretos, revisa el formato, compila y ejecuta las pruebas de la parte que cambió (`.github/workflows/ci.yml`). Un PR a `master` no repite las pruebas, porque el código ya las pasó.

#### Firma del APK

Un **APK** es el instalador de Android. Debe ir **firmado**: la firma demuestra quién lo publicó y que nadie lo modificó. Android solo acepta una actualización si lleva la misma firma que la versión instalada (Android Developers, 2026f).

1. Se creó una sola clave de firma (*release keystore*) con `keytool`, con RSA de 4096 bits.
2. La clave y sus contraseñas están en el equipo del responsable, fuera del proyecto. Gradle las lee desde la configuración personal de esa computadora.
3. `./gradlew :app:assembleRelease` genera el `app-release.apk` firmado. Sin la clave, el proyecto compila igual, pero el APK sale sin firmar.
4. El archivo se publica en GitHub Releases con la etiqueta de la versión.

El 22 de diciembre se comprobó el APK con `apksigner`, la herramienta de Android: la firma es válida, con el esquema v2.

#### R8: no activado

**R8** es la herramienta que achica el APK, quitando código que no se usa, y dificulta leerlo (Android Developers, 2026b). En `android/app/build.gradle.kts` no está activada. El APK pesa 12,4 MB. Activarla exige volver a probar toda la app, porque puede quitar código que sí hace falta. Está entre las recomendaciones de la sección 8.3.

#### Protección de secretos

- `.gitignore` impide subir archivos `.env`, claves de firma (`*.jks`, `*.keystore`) e instaladores.
- `backend/.env.example` muestra qué variables hacen falta, con valores de ejemplo.
- El CI revisa cada commit con **gitleaks**, que busca claves olvidadas.
- En producción, la clave que firma las sesiones la genera Render y no está en el código. El servidor se niega a arrancar con la clave de ejemplo.
- El secreto de GitHub vive solo en el servidor. La app conoce únicamente identificadores públicos.

#### Seguridad de la cuenta y la sesión

- **Contraseñas.** Se guarda un **hash**, un resultado que no se puede revertir, con PBKDF2 y sal (`PasswordHasher.cs`). Ni el equipo puede leer una contraseña.
- **Token.** Al entrar, el servidor entrega un **JWT**, un texto firmado que dice quién es la persona (Jones et al., 2015). Dura 7 días y va en cada pedido. Si alguien lo altera, la firma deja de coincidir.
- **Doble revisión.** El Gateway valida el token y Finance e Identity lo validan otra vez, porque también son accesibles desde internet.
- **Registro de red.** En la versión publicada no se anotan los pedidos. En la de desarrollo se omite el contenido, que podría llevar la contraseña (`NetworkModule.kt`).

**Una mejora pendiente:** el token se guarda en el almacenamiento privado de la app, que otras apps no pueden leer, pero sin cifrado adicional.

## 7. Pruebas y validación de resultados

Esta sección distingue dos cosas. **Prueba automática** es código que comprueba otro código y deja un informe. **Prueba en celular** es una persona usando la app. Solo se marca como “Probado” lo que tiene un informe guardado o una captura.

### 7.1 Pruebas automáticas

**Tabla 15.** Resultado de la última corrida

| Parte | Pruebas | Fallos | Evidencia |
| --- | --- | --- | --- |
| App Android | 209 | 0 | Informe de Gradle del 22-12-2026 y PR 43 |
| Servidor | 245 | 0 | PR 43; el número coincide con los casos escritos en `backend/tests` |

El CI de los PR 43 y 46 terminó en verde: <https://github.com/Petra761/tuki-app/actions>

Las pruebas de la app corren en la computadora con Robolectric, que imita a Android. Cubren las reglas, la base Room, la sincronización contra un servidor falso y recorridos completos de pantalla. Las del servidor levantan una base PostgreSQL real y temporal.

> **Lo que estas pruebas no demuestran.** No corren en un celular real, no miden fluidez y no usan el servidor de producción. Por eso hacen falta las secciones 7.3 a 7.5.

### 7.2 Matriz de pruebas funcionales

**Tabla 16.** Matriz de pruebas funcionales

| Caso | Resultado esperado | Automática | En celular |
| --- | --- | --- | --- |
| **Movimientos:** crear | Se guarda, cambia el saldo y aparece en la lista | Probado<br>`MovementsFlowTest`, `OfflineFirstMovementsTest` | Probado<br>capturas 9, 10 y 14 |
| **Movimientos:** ver, buscar y filtrar | El calendario, el buscador y los filtros encuentran lo mismo | Probado<br>`MovementsFlowTest`, `MovementSearchTest` | Probado<br>capturas 14 a 17 y 26 |
| **Movimientos:** editar | Se corrige el saldo de las dos cuentas si cambió de cuenta | Probado<br>`OfflineFirstMovementsTest` | Parcial: se cambió el monto, no la cuenta<br>capturas 18 y 19 |
| **Movimientos:** eliminar y deshacer | El saldo vuelve atrás; Deshacer lo recupera | Probado<br>`MovementsFlowTest`, `RejectedChangesTest` | Probado<br>captura 20 |
| **Cuentas:** crear, editar y archivar | La cuenta nueva aparece, el nombre se corrige y la archivada sale de la lista | Probado<br>`OfflineFirstAccountsTest`, `AccountsApiTests` | Parcial: solo crear<br>capturas 21, 23 y 24 |
| **Categorías:** crear y rechazar una repetida | Se guarda la nueva y no se acepta el mismo nombre | Probado<br>`OfflineSyncTest`, `CategoriesApiTests` | Parcial: solo crear<br>capturas 27 y 28 |
| **Categorías:** eliminar una en uso | No se elimina y se explica por qué | Probado en el servidor<br>`SyncUseCaseTests` | Probado<br>captura 29 |
| **Error:** datos no válidos | Se rechazan y no se guarda nada | Probado<br>`OfflineFirstMovementsTest` | Probado: monto vacío y nombre de cuenta repetido<br>capturas 13 y 22 |
| **Error:** contraseña incorrecta | Mensaje claro, sin entrar | Probado<br>`LoginViewModelTest`, `IdentityApiTests` | **[PENDIENTE de evidencia]** |
| **Error:** servidor caído | El Gateway responde un error conocido | Probado<br>`GatewayTests` | **[PENDIENTE de evidencia]** |
| **Privacidad:** dos usuarios | Ninguno ve ni cambia los datos del otro | Probado<br>`TenantIsolationTests` | No aplica |
| **Acceso:** Google y GitHub | Se entra con una cuenta real | Parcial: la respuesta externa se simula | Google: probado, captura 4<br>GitHub: **[PENDIENTE de evidencia]** |
| **Permisos** de cámara o micrófono | — | No aplica: no se usan | No aplica |
| **Active Recall** | — | No aplica: no existe | No aplica |

**Cómo se probó en el celular.** El 22 de diciembre de 2026 se recorrió la versión 0.2.0 publicada en un POCO X5 5G con Android 14, contra el servidor de producción. Los toques se enviaron desde la computadora con `adb`, la herramienta de Android para controlar un celular por cable. Se usaron dos usuarios: uno con correo y otro con Google. No se registró un usuario nuevo con correo, porque el de prueba ya existía.

El usuario de Google empezó en cero, así que sirve para comprobar las cuentas a mano:

**Tabla 17.** Movimientos de la prueba con el usuario de Google

| Paso | Cuenta | Efecto | Balance total |
| --- | --- | --- | --- |
| Crear “Caja de ahorro” con saldo inicial | Caja de ahorro | + 500,00 | 500,00 |
| Crear a “Carlos”, que debe dinero | Carlos | + 40,00 | 540,00 |
| Ingreso: sueldo | Caja de ahorro | + 1.200,00 | 1.740,00 |
| Ingreso: regalo | Efectivo | + 100,00 | 1.840,00 |
| Ingreso: venta de apuntes (Otros) | Billetera digital | + 80,00 | 1.920,00 |
| Gasto: almuerzo | Efectivo | − 15,50 | 1.904,50 |
| Gasto: internet (Servicios) | Billetera digital | − 99,00 | 1.805,50 |
| Gasto: zapatillas (Compras) | Caja de ahorro | − 230,00 | 1.575,50 |
| Reembolso del almuerzo | Efectivo | + 5,00 | 1.580,50 |
| Editar las zapatillas: de 230 a 210 | Caja de ahorro | + 20,00 | 1.600,50 |
| Gasto en modo avión: taxi (Transporte) | Efectivo | − 12,00 | 1.588,50 |

Los balances de 1.920,00, 1.580,50, 1.600,50 y 1.588,50 se leyeron en la app y coinciden con la cuenta hecha a mano.

### 7.3 Resiliencia sin conexión en un celular real

Es la prueba central de la demostración. Pasos para repetirla:

1. Abrir la app con internet y comprobar que el indicador dice “Al día”.
2. Activar el modo avión. El indicador debe cambiar a “Sin red”.
3. Registrar un gasto. Debe verse en la lista y cambiar el saldo.
4. Cerrar la app por completo desde la vista de apps recientes.
5. Abrirla otra vez, todavía en modo avión. El gasto debe seguir ahí.
6. Reiniciar el celular y repetir la comprobación.
7. Quitar el modo avión, ir a Más y tocar “Sincronizar ahora”. El indicador debe volver a “Al día”.

**Tabla 18.** Resultados en un POCO X5 5G con Android 14

| Prueba | Resultado | Evidencia |
| --- | --- | --- |
| Activar el modo avión | Probado: el indicador pasó a “Sin red” | Captura 35 |
| Registrar un gasto sin red | Probado: apareció en la lista y el balance bajó de 1.600,50 a 1.588,50 | Capturas 36, 37 y 38 |
| Cerrar la app y abrirla, todavía sin red | Probado: el gasto y el cambio pendiente seguían ahí | Captura 39 |
| Reiniciar el celular | **[PENDIENTE de evidencia]** | **[COMPLETAR: captura]** |
| Volver a tener red y sincronizar | Probado: 1 cambio subido y el indicador volvió a “Al día” | Capturas 40 y 41 |

| Captura 35. Modo avión activado | Captura 36. Registrar un gasto sin red | Captura 37. El balance ya cambió | Captura 38. El botón espera la conexión |
| :---: | :---: | :---: | :---: |
| <img src="./capturas/35-sin-red-inicio.webp" width="230" alt="Modo avión activado"> | <img src="./capturas/36-sin-red-registrar.webp" width="230" alt="Registrar un gasto sin red"> | <img src="./capturas/37-sin-red-guardado.webp" width="230" alt="El balance ya cambió"> | <img src="./capturas/38-sin-red-mas.webp" width="230" alt="El botón espera la conexión"> |

| Captura 39. Tras cerrar y abrir la app, sin red | Captura 40. Vuelve la red: 1 pendiente | Captura 41. Sincronizado |
| :---: | :---: | :---: |
| <img src="./capturas/39-sin-red-tras-cerrar-la-app.webp" width="230" alt="Tras cerrar y abrir la app, sin red"> | <img src="./capturas/40-red-recuperada.webp" width="230" alt="Vuelve la red: 1 pendiente"> | <img src="./capturas/41-sincronizado.webp" width="230" alt="Sincronizado"> |

Las pruebas automáticas respaldan además casos difíciles de repetir a mano:

- Registrar sin conexión guarda el movimiento, lo pone en cola y actualiza el saldo (`OfflineFirstMovementsTest`).
- Si se guarda algo mientras se sincroniza, no se pierde y sube en la siguiente (`OfflineSyncTest`).
- Con la sesión vencida, los pendientes se conservan (`OfflineSyncTest`).
- Actualizar la app a la versión 2 de la base conserva los cambios sin subir (`RejectedChangesTest`).
- Enviar dos veces la misma creación no la duplica (`SyncUseCaseTests`).

### 7.4 Problemas encontrados y cómo se resolvieron

Son errores reales, tomados del historial del repositorio.

**Tabla 19.** Errores corregidos durante el desarrollo

| Qué pasaba | Cómo se resolvió | Commit |
| --- | --- | --- |
| Lo que se anotaba durante una sincronización podía desaparecer de la pantalla. | El dato y su pendiente se guardan juntos, y la copia del servidor no reemplaza nada si quedan pendientes. | `c33085a` |
| El servidor podía aplicar los cambios en otro orden que el de la persona. | Se aplican en el orden en que se hicieron: un gasto llega antes que el archivado de su cuenta. | `afb1250` |
| Al activar el modo avión, el indicador no cambiaba. | Se atiende el aviso de red perdida sin volver a consultar al sistema. | `67af7b3` |
| Un cambio rechazado por el servidor se perdía. | Se guarda aparte y se muestra en Más para corregirlo. | `a3c4276` |
| El registro de red podía anotar contraseñas y tokens. | Solo se anotan la ruta, el código y la duración, y solo en desarrollo. | `1c52f5d` |
| Los montos largos se cortaban. | La letra se achica hasta que el monto entra completo. | `63ec26c` |

### 7.5 Pruebas de rendimiento

> **Sin resultados.** No hay mediciones guardadas de cuadros por segundo, tiempos ni memoria. No se afirma que la app alcance los 60 cuadros por segundo que pide la guía.

En Kotlin, el equivalente de Flutter DevTools es Android Studio Profiler y el comando `dumpsys gfxinfo`, que informa cuántos cuadros tardaron de más. Para 60 cuadros por segundo, cada uno debe dibujarse en menos de 16,7 milisegundos (1.000 ÷ 60).

**Cómo medir:** con la versión publicada, no con la de desarrollo, en el mismo celular y tres veces cada caso.

**Tabla 20.** Mediciones por completar

| Recorrido | Cuadros lentos | Tiempo | Celular |
| --- | --- | --- | --- |
| Desplazar la lista de un mes con muchos movimientos | **[COMPLETAR]** | **[COMPLETAR]** | **[COMPLETAR]** |
| Cambiar varias veces de mes | **[COMPLETAR]** | **[COMPLETAR]** | **[COMPLETAR]** |
| Abrir Inicio, con sus animaciones | **[COMPLETAR]** | **[COMPLETAR]** | **[COMPLETAR]** |
| Sincronizar un lote grande de cambios | **[COMPLETAR]** | **[COMPLETAR]** | **[COMPLETAR]** |

**Qué se hizo a favor de la fluidez**, sin haberlo medido: el acceso a la base y a la red va fuera del hilo de la pantalla, y las listas solo cargan el mes visible y el anterior. **Un punto a vigilar:** el resumen del mes y el buscador se calculan en el hilo principal (`MovementsViewModel.kt`). Con miles de datos convendría moverlo.

## 8. Conclusiones y recomendaciones

### 8.1 Cumplimiento de los objetivos

**Tabla 21.** Grado de cumplimiento

| Objetivo | Grado | Sustento |
| --- | --- | --- |
| OE1. Diseño y clases de datos | Cumplido | Modelos en ambas partes, con el dinero en centavos (sección 6.3). Prototipo y guía visual en `docs/producto/` y `DESIGN.md`. |
| OE2. Base local y CRUD | Cumplido | Room con siete tablas, 209 pruebas sin fallos y prueba en modo avión en un celular real. Falta la del reinicio. |
| OE3. Capas y flujo en un sentido | Cumplido, con atajos declarados | El dominio no depende de Android. Inicio, Movimientos y acceso tienen excepciones (sección 6.4). |
| OE4. Concurrencia y errores | Cumplido en parte | Corrutinas y errores controlados. Falta medir la fluidez. |
| OE5. Servidor y sincronización | Cumplido | Desplegado en Render, con 245 pruebas, entre ellas la de separación de datos. |
| OE6. APK, pruebas y secretos | Cumplido en parte | APK firmado y publicado, con CI. R8 no está activado. |

### 8.2 Conclusiones

- **El objetivo general se alcanzó en lo funcional.** Una persona puede registrar gastos e ingresos en todas sus cuentas y ver cuánto tiene y en qué gasta, con o sin red. Falta comprobar con usuarios si eso cambia su manera de gastar.
- **Guardar primero en el celular fue la decisión que más pesó.** Hizo la app útil sin señal, pero trajo los errores más difíciles: orden de los cambios, datos que se pisan y rechazos. La mayoría de los de la sección 7.4 vienen de ahí.
- **Separar en capas ayudó cuando hubo que cambiar de rumbo.** El modo sin conexión se agregó al final, sin rehacer las pantallas de cuentas, categorías e Inicio.
- **Dejar Flutter tuvo un costo.** Se ganó el uso directo de las herramientas de Android y se perdió la versión para iPhone y la coincidencia con la guía.
- **La relación con el agro es una posibilidad, no un resultado.** Sin hablar con productores no se puede afirmar que les sirva.

**Aprendizajes del equipo:** **[COMPLETAR: una frase de cada integrante sobre lo que aprendió]**.

### 8.3 Recomendaciones

**Tabla 22.** Mejoras propuestas, por prioridad

| Mejora | Para qué |
| --- | --- |
| Medir el rendimiento y completar la sección 7.5 | Saber si la app es fluida en celulares de gama media y baja |
| Activar R8 y volver a probar | Un APK más liviano y más difícil de copiar |
| Pasar la base de datos a un plan pagado antes del 19 de enero de 2027 | La gratuita vence y se perderían los datos del servidor |
| Agregar traslados entre cuentas | Que sacar dinero del cajero o cobrar una deuda no infle los totales del mes |
| Sincronizar en segundo plano y solo lo nuevo | No depender de un botón y gastar menos datos |
| Avisar cuando dos celulares cambian lo mismo | Hoy gana el último sin avisar |
| Avisar cuando un gasto deja una cuenta en negativo | Hoy se registra sin aviso |
| Cifrar el token guardado en el celular | Más protección si alguien accede al equipo |
| Conversar con pequeños productores | Comprobar o descartar la hipótesis de la sección 4.4 antes de crear funciones para ellos |
| Publicar en Play Store con formato `.aab` | Instalar y actualizar sin descargar un archivo a mano |

Las API de clima o mapas que sugiere la guía tendrían sentido solo si la validación con productores muestra que las necesitan.

## 9. Referencias y anexos

### 9.1 Referencias bibliográficas

Android Developers. (2026a, 17 de diciembre). *Build an offline-first app*. Google. <https://developer.android.com/topic/architecture/data-layer/offline-first>

Android Developers. (2026b, 21 de diciembre). *Enable app optimization with R8*. Google. <https://developer.android.com/topic/performance/app-optimization/enable-app-optimization>

Android Developers. (2026c, 5 de octubre). *Guide to app architecture*. Google. <https://developer.android.com/topic/architecture>

Android Developers. (2026d, 7 de diciembre). *Kotlin coroutines on Android*. Google. <https://developer.android.com/kotlin/coroutines>

Android Developers. (2026e, 18 de diciembre). *Save data in a local database using Room*. Google. <https://developer.android.com/training/data-storage/room>

Android Developers. (2026f, 15 de diciembre). *Sign your app*. Google. <https://developer.android.com/studio/publish/app-signing>

Android Developers. (2026g, 25 de noviembre). *StateFlow and SharedFlow*. Google. <https://developer.android.com/kotlin/flow/stateflow-and-sharedflow>

Banco Central de Bolivia. (2026). *Informe de vigilancia del sistema de pagos 2025*. <https://www.bcb.gob.bo/webdocs/publicacionesbcb/2026/05/24/IVSP%202025vf.pdf>

Equipo Tuki. (2026). *tuki-app* (Versión 0.2.0) [Software]. GitHub. <https://github.com/Petra761/tuki-app>

Flutter. (2026, 23 de noviembre). *Concurrency and isolates*. Google. <https://docs.flutter.dev/perf/isolates>

Jones, M., Bradley, J. y Sakimura, N. (2015). *JSON Web Token (JWT)* (RFC 7519). Internet Engineering Task Force. <https://www.rfc-editor.org/rfc/rfc7519.html>

Martin, R. C. (2012, 13 de agosto). The Clean Architecture. *The Clean Code Blog*. <https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html>

Microsoft. (s.f.). *Global query filters*. Microsoft Learn. Recuperado el 22 de diciembre de 2026, de <https://learn.microsoft.com/en-us/ef/core/querying/filters>

Naciones Unidas. (s.f.-a). *Crecimiento económico*. Objetivos de Desarrollo Sostenible. Recuperado el 22 de diciembre de 2026, de <https://www.un.org/sustainabledevelopment/es/economic-growth/>

Naciones Unidas. (s.f.-b). *Infraestructura*. Objetivos de Desarrollo Sostenible. Recuperado el 22 de diciembre de 2026, de <https://www.un.org/sustainabledevelopment/es/infrastructure/>

Nottingham, M., Wilde, E. y Dalal, S. (2023). *Problem Details for HTTP APIs* (RFC 9457). Internet Engineering Task Force. <https://www.rfc-editor.org/rfc/rfc9457.html>

Oliva Oller, P. R., Flores Higueras, E. y Espinoza Marquez, L. (2018). Diagnóstico de fertilidad de suelos y técnicas de fertilización en viñedos comerciales del valle central de Tarija. *Agrociencias, 3*(5), 7–17. <https://dicyt.uajms.edu.bo/revistas/index.php/agrociencias/article/download/667/667>

StatCounter. (2026). *Mobile operating system market share in Plurinational State of Bolivia: November 2026*. Recuperado el 22 de diciembre de 2026, de <https://gs.statcounter.com/os-market-share/mobile/bolivia>

### Anexo A. Capturas

Las 41 capturas de la app están en las secciones 6.1, 6.4 y 7.3, junto al texto que explican. Los archivos están en la carpeta `docs/presentables/informe/capturas/`.

#### Capturas del repositorio

Tomadas el 22 de diciembre de 2026 de las páginas públicas del proyecto.

![Repositorio público Petra761/tuki-app](./imagenes/repo.png)

**Figura 5.** Repositorio público `Petra761/tuki-app`.

![Versión 0](./imagenes/release.png)

**Figura 6.** Versión 0.2.0 publicada, con el instalador.

![Revisiones automáticas de los PR, en verde](./imagenes/ci.png)

**Figura 7.** Revisiones automáticas de los PR, en verde.

### Anexo B. Glosario

**Tabla 23.** Términos técnicos en una frase

| Término | Qué es |
| --- | --- |
| **API** | La lista de pedidos que el servidor sabe responder. |
| **APK** | El archivo con el que se instala una app en Android. |
| **Backend o servidor** | La parte del sistema que corre en internet y guarda la copia central de los datos. |
| **Caso de uso** | Una clase que hace una sola cosa del negocio, como guardar un movimiento. |
| **CI** | Revisión automática que corre en GitHub con cada propuesta de cambio. |
| **Compose** | La herramienta de Android para describir pantallas con código. |
| **Corrutina** | Una tarea que puede pausarse sin congelar la pantalla. |
| **CRUD** | Crear, leer, actualizar y eliminar. |
| **DAO** | La interfaz de Room donde están escritas las consultas a la base local. |
| **DTO** | Una clase con la forma exacta de lo que viaja por internet. |
| **Flow** | Una fuente de datos que avisa cada vez que hay un valor nuevo. |
| **Gateway** | La puerta única del servidor: revisa la sesión y reparte los pedidos. |
| **Hash** | El resultado de una fórmula que no se puede revertir; así se guardan las contraseñas. |
| **Idempotente** | Que repetirlo no cambia el resultado: enviarlo dos veces no duplica nada. |
| **JWT o token** | Un texto firmado por el servidor que demuestra quién es la persona. |
| **Migración** | Los pasos para cambiar las tablas de una base sin perder datos. |
| **Mutex** | Un candado que deja pasar una tarea a la vez. |
| **MVVM** | Separar la pantalla (View) de quien guarda su estado (ViewModel) y de los datos (Model). |
| **Offline-first** | Que la app funciona primero con los datos del celular. |
| **Repositorio (en el código)** | La clase que decide de dónde salen y dónde se guardan los datos. |
| **Room** | La librería oficial de Android para usar una base de datos local. |
| **Tenant** | El espacio de datos propio de cada usuario. |
| **Transacción** | Un grupo de cambios que se guardan todos o no se guarda ninguno. |
| **UDF** | Los eventos suben desde la pantalla y el estado baja hacia ella, siempre en ese sentido. |
| **ViewModel** | La clase que guarda el estado de una pantalla y responde a sus toques. |

### Anexo C. Reparto del trabajo

Según el historial de git del repositorio.

**Tabla 24.** Aportes por integrante

| Integrante | Aportes principales |
| --- | --- |
| Herberth **[COMPLETAR: apellidos]** | Coordinación (Scrum Master), servidor, diseño visual, CI, despliegue, movimientos, correcciones del modo sin conexión, firma y publicación. |
| **Alejandro Garzon** | Acceso con correo, Google y GitHub en la app, perfil, y primera versión del modo sin conexión, incluido el servicio `/sync` del servidor. |
| **Jorge Gonzales** | Gestión de cuentas: reglas, conexión con el servidor, pantallas, formularios y sus pruebas. |
| **Ivar Tarifa** | Categorías e Inicio con su gráfico, y sus pruebas. |
| **Marcelo Llanos** | Diagrama de secuencia “Registrar un movimiento”. |

**Forma de trabajo.** Se organizó con Scrum, en tres etapas cortas (sprints) entre el 10 y el 21 de diciembre, más el cierre del día 22. Las tareas se llevaron en Jira (`docs/proceso/scrum.md`).

**Uso de inteligencia artificial.** El equipo usó asistentes de código con IA, con reglas escritas en `AGENTS.md`. Los cambios se integran por PR, con las revisiones automáticas en verde.

### Anexo D. Dónde está cada cosa

**Tabla 25.** Guía para encontrar una parte del código

| Si preguntan por… | Está en… |
| --- | --- |
| **Registrar un movimiento** | `android/…/feature/movements/`: `ui/MovementFormViewModel.kt`, `domain/SaveMovementUseCase.kt`, `data/OfflineFirstMovements.kt` |
| **Tablas del celular** | `android/…/core/offline/TukiEntities.kt` y `TukiDatabase.kt` |
| **Consultas a la base local** | `android/…/core/offline/TukiDaos.kt` |
| **Sincronización en la app** | `android/…/core/offline/SyncCoordinator.kt` |
| **Sincronización en el servidor** | `backend/src/Tuki.Finance/Services/ApplySyncBatchUseCase.cs` |
| **Detección de red** | `android/…/core/offline/ConnectivityObserver.kt` |
| **Sesión y token en la app** | `android/…/core/network/SessionManager.kt` y `AuthInterceptor.kt` |
| **Cálculo del saldo** | `android/…/core/offline/LocalBalances.kt` |
| **Conversión de centavos** | `android/…/feature/accounts/domain/MoneyCents.kt` |
| **Colores y tipografía** | `android/…/core/designsystem/` y `android/DESIGN.md` |
| **Separación entre usuarios** | `backend/src/Tuki.Finance/Data/FinanceContext.cs` |
| **Firma y versión del APK** | `android/app/build.gradle.kts` y `docs/proceso/publicar-la-app.md` |
| **Despliegue** | `render.yaml` y `backend/README.md` |

“…” reemplaza a `app/src/main/kotlin/bo/tuki/app`.

### Anexo E. Servicios del servidor

Todas las rutas empiezan con `/api/v1`. Salvo las de acceso y `/health`, exigen sesión. El detalle está en `docs/api/openapi.yaml`.

**Tabla 26.** Rutas de la API

| Ruta | Operaciones | Servicio |
| --- | --- | --- |
| `/health` | Comprobar que el servidor responde | Gateway |
| `/auth/register`, `/auth/login` | Registrarse y entrar con correo | Identity |
| `/auth/google`, `/auth/github` | Entrar con Google o GitHub | Identity |
| `/me` | Ver el perfil | Identity |
| `/accounts` | Listar, crear, ver, editar y archivar cuentas | Finance |
| `/categories` | Listar, crear, editar y eliminar categorías | Finance |
| `/movements` | Listar, crear, ver, editar y eliminar movimientos | Finance |
| `/summary/balance`, `/summary/month` | Saldo total y resumen de un mes | Finance |
| `/sync` | Descargar todo (GET) y subir los cambios pendientes (POST) | Finance |

La app publicada usa sobre todo `/auth`, `/me` y `/sync`: las cuentas, las categorías, los movimientos y los resúmenes los lee y los calcula en el celular. Este es un ejemplo de lo que envía al sincronizar un gasto de Bs 15,50, con identificadores abreviados:

```json
{ "operations": [ {
    "operationId": "7f1c…", "entityType": "movement", "action": "create",
    "entityId": "a93e…",    "type": "expense",        "amountCents": 1550,
    "date": "2026-12-22",   "note": "Almuerzo",
    "accountId": "0b6d…",   "categoryId": "c4e2…"
} ] }
```
