# Carga y error

Fecha de redacción: 14-12-2026

Autor: Herberth

Cómo se ven las esperas y los fallos de conexión en la app Android. Varias historias piden indicador de carga y la opción de reintentar.

## Cuál usar

| Caso | Qué se muestra |
| ---- | -------------- |
| Cargar una lista o una pantalla | Bloques con la forma del contenido, que pulsan |
| Una tarea que tarda, como guardar o iniciar sesión | Indicador giratorio a pantalla completa, con un mensaje |
| Falla la conexión | "Sin conexión", una explicación y **Reintentar** |

## Indicador giratorio

Un aro que gira alrededor del logo, el mensaje de lo que se está haciendo y, debajo, "Esto puede tardar unos segundos". Pasados 8 segundos dice "Está tardando más de lo normal. No cierres la app".

Con "reducir movimiento", el aro no gira: se atenúa y vuelve, para seguir indicando actividad.

## Pendientes

- Los 8 segundos son provisionales.
- Falta decidir si la espera larga se puede cancelar.
