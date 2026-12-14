# Bienvenida y acceso con correo

Fecha de redacción: 14-12-2026

Autor: Herberth

Wireframe de las pantallas sin sesión de la app Android: la bienvenida y el acceso o registro con correo. No tienen barra inferior.

## Qué entra primero

| Acceso | Historia en Jira | Prioridad |
| ------ | ---------------- | --------- |
| Correo y contraseña | TK-62 | Principal |
| Google | TK-63 | Principal |
| Crear cuenta con correo | TK-65 | Sin sprint: solo si sobra tiempo |
| GitHub | TK-66 | Sin sprint: solo si sobra tiempo |

El diseño incluye las cuatro. Mientras TK-65 y TK-66 no se programen, sus botones y enlaces no deben mostrarse.

## Bienvenida

De arriba hacia abajo:

1. Logo y nombre.
2. Las formas de las tarjetas de [Cuentas](./cuentas.md) en abanico, sobre un círculo.
3. Título "Tu dinero claro, en un solo lugar" y una frase.
4. "Continuar con Google" (lima), "Continuar con GitHub" y "Continuar con correo".

## Acceso con correo

Una sola pantalla con dos modos: entrar y crear cuenta.

Al **entrar** se ve así:

1. Botón de volver e isotipo grande saliendo por la esquina superior derecha.
2. Título grande con resaltado: "Hola de nuevo" o "Crea tu cuenta".
3. Campos de [línea simple](./README.md#campos-de-texto): correo y contraseña. La contraseña tiene un botón para verla.
4. Botón principal con flecha.
5. "o continúa con" Google y GitHub.
6. Enlace para cambiar de modo.

Al **crear cuenta** los campos son cuatro: nombre, correo, contraseña y confirmar contraseña. Para que quepan, el título va en una línea, el isotipo es más pequeño y no se muestran los botones de Google y GitHub, que quedan en la bienvenida. El botón de ver la contraseña muestra las dos.

TK-65 pide solo correo y contraseña. Nombre y confirmación son una decisión posterior de diseño, así que hay que actualizar esa historia.

## Validación y errores

- El nombre es obligatorio, hasta 50 caracteres.
- Las dos contraseñas deben coincidir. El aviso aparece al enviar, o cuando la segunda ya tiene tantos caracteres como la primera.
- El correo se valida sin contar espacios al inicio o al final. Si es válido, aparece un check en el campo.
- Al crear cuenta, un medidor de 8 tramos muestra cuántos caracteres faltan.
- Al enviar con errores, el foco va al primer campo con error.
- Credenciales incorrectas, sin conexión (con "Reintentar") y correo ya registrado (con "Entrar") muestran un mensaje sobre el botón.
- En el prototipo se ven agregando a la dirección `?estado=credenciales`, `?estado=sinred` o `?estado=existe`. Para el registro, `?modo=crear`.

## Para quien lo implemente en Android

Son recomendaciones sin probar en la app:

- Usar `imePadding()` y reducir el título cuando el teclado está abierto, porque si no tapa el botón principal.
- En pantallas bajas, reducir la altura del abanico para que "Continuar con correo" no quede fuera.
- La contraseña nunca se guarda en el dispositivo (TK-62).
- El botón de Google debe cumplir las guías de marca de Google. **Sin verificar:** el prototipo usa un ícono genérico.

## Pendientes

- **Recuperar contraseña:** no hay historia en Jira ni diseño. Quien la olvide no podrá entrar con su correo.
- Mismo correo en Google y en correo y contraseña: TK-63 solo lo propone.
- Estado de carga mientras responde el servidor: sin diseñar.
