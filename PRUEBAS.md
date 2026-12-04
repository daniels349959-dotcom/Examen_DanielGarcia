# Pruebas de la aplicación de gestión de incidencias

## Resultados observados

| Comprobación | Resultado |
| --- | --- |
| Abrir el selector desde **Elegir imagen** | Correcto. El selector de Android se abrió y mostró la vista de imágenes recientes vacía. |
| Copiar una imagen de prueba al emulador | Falló la copia del archivo `foto_impresora.xml` con `adb push`. El archivo es un recurso XML del proyecto. Queda por probar la copia con un JPG o PNG. |
| Volver a lanzar la app desde Android Studio o ADB | Bloqueado. ADB mostró `emulator-5554 offline`, incluso tras reiniciar su servidor. No se pudo comprobar el arranque en ese intento. |
| Revisar los recursos XML del repositorio | Correcto. Se analizaron 26 archivos XML y no se encontraron referencias sin definir entre los recursos de esos archivos. |
| Compilar con `./gradlew --no-daemon :app:assembleDebug` en el entorno de revisión | Bloqueado. El entorno no pudo descargar Gradle 8.13. La compilación quedó sin verificar. |

## Pendiente de comprobar en Android

| Comprobación | Resultado |
| --- | --- |
| Elegir un JPG o PNG y ver la vista previa | Pendiente |
| Guardar una incidencia y verla en el listado | Pendiente |
| Marcar una incidencia como resuelta y ver el cambio en el listado | Pendiente |
| Volver a abrir la app y comprobar que conserva la incidencia, la foto y el estado | Pendiente |
| Comprobar qué anuncia TalkBack al enfocar **Nueva incidencia** y **Volver** | Pendiente |
| Comprobar cómo se muestra un título largo en el listado y si la descripción completa se puede leer en el detalle | Pendiente |
