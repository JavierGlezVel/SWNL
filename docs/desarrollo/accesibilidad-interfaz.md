# Legibilidad y accesibilidad

## Alcance

- La navegación inferior mide las etiquetas con la fuente del sistema. Si no
  caben en una fila, reparte los destinos en filas equilibradas, sin reducir la
  letra ni truncar los nombres. Mantiene selección, iconos y estado de cada ruta.
- Las acciones de edición y borrado pueden saltar de línea cuando no caben.
- Los campos de repeticiones y peso se muestran apilados para conservar etiquetas
  y áreas de entrada legibles con texto ampliado.
- Los encabezados de Entrenar, Rutinas y Metas se identifican como títulos para
  lectores de pantalla. Las acciones repetidas de las metas incluyen su contexto.

## Comprobaciones manuales

En Android, comparar tamaño de fuente 100 % y 150 % (restaurar el original al
terminar): navegar por las cinco secciones, abrir Crear meta, recorrer los pasos
para programar una sesión y revisar los botones de edición y eliminación.
Comprobar que se puede desplazar la pantalla y alcanzar la acción final cuando
el teclado está abierto.

Pendiente de un dispositivo Apple: VoiceOver, tamaños de accesibilidad y
navegación por las pantallas con teclado. La compilación de iOS en CI no sustituye
esa prueba manual. TalkBack también requiere una revisión auditiva real.

## Validación realizada

- `./kotlin test -p android`: 116 tests superados.
- `./kotlin build -p android`: compilación correcta; APK instalado sin borrar datos.
- Emulador Android: barra en una fila con fuente al 100 % y en dos filas al
  150 %, nombres completos; navegación a Entrenar y Nutrición comprobada desde
  ambas filas. Entrenar mantiene separación y permite que las acciones largas
  ocupen varias líneas. Restaurada la escala original (1.0).
- `git diff --check`: correcto. iOS pendiente de CI para este bloque sin publicar.
