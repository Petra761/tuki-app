# Publicar la app

Fecha de redacción: 22-12-2026

Autor: Herberth

Cómo se genera el APK firmado que se descarga desde GitHub Releases. La app publicada habla con el [backend desplegado](../../backend/README.md#backend-desplegado).

## Contenido

- [Clave de firma](#clave-de-firma)
- [Generar el APK](#generar-el-apk)
- [Ingreso con Google](#ingreso-con-google)
- [Publicar una versión](#publicar-una-versión)

## Clave de firma

Android solo instala una actualización si lleva la misma firma que la versión instalada. Por eso hay una sola clave, que guarda Herberth con una copia de respaldo. Ni el archivo ni las contraseñas van en el repositorio.

La clave se crea una sola vez:

```bash
keytool -genkeypair -v -keystore ~/tuki-release.jks -alias tuki -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=Tuki, C=BO"
```

Los datos van en `~/.gradle/gradle.properties`, que está fuera del proyecto:

```properties
tuki.signing.storeFile=/ruta/completa/tuki-release.jks
tuki.signing.storePassword=
tuki.signing.keyAlias=tuki
tuki.signing.keyPassword=
```

Con `keytool` actual las dos contraseñas son la misma. Sin estos datos, el release compila pero queda sin firmar y no se puede instalar.

## Generar el APK

Desde la raíz del proyecto:

```bash
./gradlew :app:assembleRelease
```

El APK firmado queda en `android/app/build/outputs/apk/release/app-release.apk`.

## Ingreso con Google

Google reconoce a la app por su paquete y su firma. La huella SHA-1 de la clave se registra en Google Cloud, en un ID de cliente de tipo Android con el paquete `bo.tuki.app`. Sin eso, el ingreso con Google falla en el APK publicado.

```bash
keytool -list -v -keystore ~/tuki-release.jks -alias tuki
```

## Publicar una versión

1. Subir `versionCode` y `versionName` en `android/app/build.gradle.kts`. `versionCode` siempre aumenta.
2. Unir `develop` a `master` con un PR que nombre la versión. Render actualiza el backend solo.
3. Generar el APK firmado desde `master` y probarlo en un celular.
4. Crear la Release en GitHub con la etiqueta de la versión y adjuntar el APK.

La versión de prueba (debug) y la publicada tienen firmas distintas: para pasar de una a otra hay que desinstalar, y se pierden los cambios sin sincronizar.
