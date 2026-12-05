# YahirTV

Aplicación Android TV con catálogo de metadatos servido por un Cloudflare Worker. La clave TMDB se mantiene como secreto del Worker y nunca forma parte de la aplicación.

## Catálogo Android TV

La pantalla utiliza `BuildConfig.YAHIRTV_API_BASE` para conectar con el Worker. El catálogo carga películas populares, mejor valoradas, tendencias semanales y series populares. Las imágenes y metadatos se muestran desde TMDB; esto no habilita derechos de reproducción.

Para cambiar el endpoint, actualiza `YAHIRTV_API_BASE` en `app/build.gradle.kts`.
