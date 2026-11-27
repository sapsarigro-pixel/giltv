GROTV IPTV - Proyecto Android inicial

Incluye:
- Interfaz sencilla para teléfono y Android TV / TV Box.
- Carga de listas M3U/M3U8 por URL.
- Conexión Xtream Codes para obtener canales en vivo.
- Reproductor integrado con AndroidX Media3 / ExoPlayer.

IMPORTANTE:
- Este proyecto es una primera versión funcional (MVP), no una aplicación comercial terminada.
- La carga M3U actual usa URL remota; la importación de archivos locales y la biblioteca persistente se pueden añadir en una siguiente versión.
- La conexión Xtream implementada carga canales en vivo. Películas y series requieren ampliar las llamadas de catálogo y temporadas/episodios.
- El proveedor IPTV debe permitir el acceso y el contenido debe ser legal y autorizado.
- No se incluyen listas, canales, películas ni credenciales.

Cómo abrir:
1. Extrae GROTV_Android_Project.zip.
2. Android Studio > Open > selecciona la carpeta GROTV_Android_Project.
3. Espera Gradle Sync.
4. Run para probar; Build > Build APK(s) para compilar.

Requisitos:
- Android Studio reciente.
- JDK 17.
- SDK Android 35.
- Conexión a Internet para descargar dependencias Gradle la primera vez.

Application ID: com.grotv.player
Min SDK: 23
