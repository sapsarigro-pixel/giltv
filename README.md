# TVLive Pro para Android, Android TV y Fire TV

Proyecto completo en **Kotlin + Jetpack Compose + Media3 ExoPlayer** inspirado en IPTV Smarters Pro.

## Cómo generar el archivo .APK

### Opción 1 — Android Studio (1 clic)
1. Descomprime `TVLive-Pro-Android.zip`.
2. Abre la carpeta en **Android Studio** (File > Open).
3. Espera a que Gradle sincronice las dependencias.
4. Ve a **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. El archivo compilado quedará en `app/build/outputs/apk/debug/app-debug.apk`, listo para instalar en tu celular Android, Android TV, Google TV o Fire TV Stick.

### Opción 2 — Sin instalar nada (GitHub Actions automático)
1. Sube esta carpeta a un repositorio privado o público de GitHub.
2. El archivo incluido `.github/workflows/build-apk.yml` compilará automáticamente el APK en la nube.
3. Descarga `TVLive-Pro-debug-apk` desde la pestaña **Actions** de GitHub.
