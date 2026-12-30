# EMPIRE FRONT

Juego Android de estrategia y conquista territorial, en orientación horizontal.

## Compilar la APK
El repositorio incluye un workflow de GitHub Actions en `.github/workflows/android-apk.yml`.
Cada push a `main` compila la APK debug y la publica como artefacto `EMPIRE-FRONT-APK`.

1. Abre la pestaña **Actions** del repositorio.
2. Entra en **Build Android APK**.
3. Abre la ejecución más reciente cuando termine correctamente.
4. Descarga el artefacto **EMPIRE-FRONT-APK** y extrae el archivo `app-debug.apk`.
5. Pasa el APK a tu móvil Android e instálalo.

## Tecnología
- Java y Android SDK.
- Renderizado 2D con Android Canvas.
- Modo horizontal y funcionamiento sin conexión.
- Android 6.0 o posterior.

La APK solo debe considerarse lista cuando la ejecución de GitHub Actions termine en verde y el artefacto pueda descargarse.
