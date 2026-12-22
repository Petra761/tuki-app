# Reglas de la app Android

Se suman a las del [AGENTS.md](../AGENTS.md) de la raíz.

- Kotlin y Compose, un solo módulo Gradle, paquete `bo.tuki.app`.
- Paquetes por función: `feature/<nombre>/{domain,data,ui}`. `domain` es Kotlin puro, sin dependencias de Android.
- Las pantallas hablan con un `ViewModel`, que llama a casos de uso.
- Koin para inyección, Retrofit para la API y Room como caché local para modo offline con sincronización manual (`/api/v1/sync`).
- Dinero en `Long` (centavos); convertir a bolivianos solo al mostrar y al leer lo que escribe la persona. Nunca `Double` ni `Float`. Los campos de monto aceptan signo menos.
- Los textos visibles van en `strings.xml`; nada de texto fijo en el código.
- Si el endpoint aún no existe, usar un repositorio falso detrás de la misma interfaz.
- Cada pantalla muestra solo la información necesaria, con pocos pasos y valores por defecto sensatos (criterios de UX en `docs/producto/historias-de-usuario.md`).
- Colores, tipografías y componentes siguen `DESIGN.md`.
