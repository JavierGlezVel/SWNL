# Metas deportivas medibles

## Alcance del bloque

En Progreso, cada cuenta puede crear, editar o eliminar metas del deporte actual.
Gimnasio y fútbol admiten número de sesiones y minutos entrenados. Running admite
además kilómetros. No se modifica la categoría de objetivo general del perfil.

Cada meta tiene cantidad positiva y fechas de inicio/fin inclusivas. Se admiten
periodos pasados, actuales y futuros. El avance se calcula desde sesiones
finalizadas, usando su fecha de inicio en la zona horaria actual del dispositivo.
Una sesión que cruza medianoche cuenta completa en su día de inicio. No se suman
sesiones activas/programadas ni distancia desconocida. Eliminar o corregir una
sesión recalcula el avance; no se guarda un porcentaje independiente que pueda
quedar desactualizado. Una meta alcanzada muestra el total real aunque supere el
objetivo; la barra visual se limita al 100 %.

Los estados son Programada, En curso, Periodo finalizado o Conseguida. Las metas
no se renuevan automáticamente ni envían recordatorios en este bloque. Se guardan
localmente por cuenta mediante Room, sin sincronización con Supabase.

## Revisión manual

1. Running → Progreso → Crear meta: 5 km, desde hoy hasta dentro de una semana.
2. Registrar una sesión finalizada de 2 km y comprobar 2/5 km.
3. Programar otra sesión: no debe aumentar el avance.
4. Editar o eliminar la sesión finalizada: el avance debe recalcularse.
5. Editar la meta, cerrar/reabrir la app y comprobar persistencia.
6. Cambiar de deporte/cuenta: sus metas deben permanecer separadas.
7. Introducir cero, cantidad inválida o fecha final anterior: no debe guardarse.

Las pruebas cubren reglas, fechas, errores de guardado y migración/persistencia.

## Validación del 10 de diciembre de 2026

- `./kotlin test -p android`: 116 tests superados, incluidos cálculo de metas,
  reintento de guardado y migración 7→8 con edición, reapertura y aislamiento.
- `./kotlin build -p android`: compilación correcta.
- APK instalado conservando los datos del emulador. Verificados Progreso → Mis
  metas, diálogo de creación y apertura del calendario en Gimnasio; los diálogos
  se cerraron sin crear registros de prueba en la cuenta del usuario.
- iOS pendiente de CI cuando se autorice publicar este bloque.

## Legibilidad de las pantallas

Entrenar, Rutinas y Progreso agrupan textos y controles con `spacedItem`, una
columna con 12 dp de separación interna. El espacio entre elementos de la lista
no bastaba cuando varios textos o botones pertenecían al mismo elemento. Se
mantienen las tarjetas y sus márgenes existentes, y se separa el indicador de
carga del texto en Nutrición.
