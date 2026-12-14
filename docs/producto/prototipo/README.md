# Prototipo visual

Fecha de redacción: 11-12-2026

Autor: Herberth

Referencia visual de la app Android de Tuki, en HTML. **No es el código de la app**, que se hace en Compose. Sirve para ver cómo debe verse el producto y para comparar la app contra él.

## Cómo abrirlo

Abre `index.html` con doble clic en un navegador. No hay que instalar nada. Los datos son de ejemplo y se generan en el navegador.

La fuente (Rubik) y los íconos (Tabler) se cargan desde internet. Sin conexión se ve con la tipografía del sistema y sin íconos.

## Estructura

Cada pantalla es un archivo aparte, para leer solo la que se necesita.

```text
prototipo/
├── index.html          índice: solo enlaza a cada pantalla
├── inicio.html         pantalla Inicio
├── movimientos.html    pantalla Movimientos
├── cuentas.html        pantalla Cuentas
├── nueva-cuenta.html   formulario de nueva cuenta
├── movimiento-nuevo.html  registrar un gasto o un ingreso
├── bienvenida.html     primera pantalla sin sesión
├── correo.html         entrar o crear cuenta con correo
├── mas.html            pantalla Más
├── movimiento.html     detalle de un movimiento
├── cuenta-editar.html  editar y archivar una cuenta
├── categorias.html     lista de categorías
├── categoria.html      crear y editar una categoría
├── ajustes.html        perfil y ajustes
├── estados.html        carga y error de conexión
├── cargando.html       indicador giratorio
└── compartido/
    ├── estilos.css     colores por tema, marco del celular, barra inferior
    ├── tarjetas.css    tarjetas de cuenta, usadas por Cuentas y Nueva cuenta
    ├── datos.js        datos de ejemplo y formato de dinero
    ├── logo.js         copia del logo para las pantallas de acceso
    ├── formas.css      cabecera, campos, botones y diálogos de las pantallas secundarias
    ├── formas.js       diálogo de confirmación, foco y texto seguro
    └── marco.js        tema claro y oscuro, barra inferior y hoja de registro
```

Cada pantalla trae su propio estilo y su propia lógica dentro de su HTML. Lo que comparten está en `compartido/`.

## Qué describe cada pantalla

Las decisiones de cada una están en [Wireframes](../wireframes/README.md):

- [Pantalla Inicio](../wireframes/inicio.md)
- [Pantalla Movimientos](../wireframes/movimientos.md)
- [Pantalla Cuentas](../wireframes/cuentas.md)
- [Formulario de nueva cuenta](../wireframes/nueva-cuenta.md)
- [Pantalla Más](../wireframes/mas.md)
- [Bienvenida y acceso con correo](../wireframes/acceso.md)
- [Registrar un gasto o un ingreso](../wireframes/movimiento-nuevo.md)
- [Categorías](../wireframes/categorias.md)
- [Detalle y edición de un movimiento](../wireframes/movimiento.md)
- [Carga y error](../wireframes/estados.md)
- [Navegación principal](../wireframes/navegacion.md)

## Cómo agregar una pantalla

1. Copia `inicio.html` con el nombre nuevo.
2. Cambia el título y `Tuki.montar({...})`: el título, la clave `pantalla`, si lleva botón `+` y la función `contenido`.
3. Agrega el destino en la lista `NAV` de `compartido/marco.js` si va en la barra inferior.
4. Enlázala desde `index.html`.
