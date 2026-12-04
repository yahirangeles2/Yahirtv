# YahirTV

Aplicación Android TV para reproducir canales gratuitos y legales en México.

## Requisitos

- Android Studio Ladybug o posterior
- JDK 17
- Android 12 / API 31 como objetivo
- Device o emulador Android TV

## Construir

```bash
./gradlew assembleDebug
```

La APK quedará en `app/build/outputs/apk/debug/app-debug.apk`.

## Arquitectura inicial

- Kotlin
- Jetpack Compose for TV
- Media3 ExoPlayer para HLS/DASH
- Navigation Compose
- API de TMDB preparada, sin incluir la clave en el APK

> No agregues enlaces IPTV sin confirmación escrita de autorización, territorio y vigencia.
