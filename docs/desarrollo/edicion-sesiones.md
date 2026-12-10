# Edición de sesiones

Desde Entrenar, abrir una sesión y pulsar «Reprogramar o editar» (programadas) o
«Editar datos de la sesión» (activas/finalizadas).

- Nombre y notas se pueden corregir en cualquier estado.
- Una programada permite elegir fecha/hora futura y duración prevista.
- Una finalizada permite corregir inicio y duración real, sin terminar en el futuro.
- Una activa conserva inicio, tiempo y estado; se finaliza desde su acción habitual.
- Duración en minutos y segundos: abrir/guardar no redondea una sesión cronometrada.
  Se admiten hasta 24 horas al cambiar la duración; una duración histórica mayor
  puede conservarse al corregir otros campos.
- Se preservan identificador, deporte, series, resultados, esfuerzo y valoración.
  El mismo registro se actualiza: no se crea una segunda sesión. Las métricas y
  metas se recalculan a partir de los datos corregidos.
- Un fallo de escritura mantiene el borrador y la sesión original. Se puede
  reintentar o cancelar. Durante la escritura se bloquean acciones duplicadas.

No cambia el esquema de base de datos. El almacenamiento sigue siendo local por
cuenta. Las horas se eligen en la zona del dispositivo; una hora inexistente por
cambio horario se rechaza mediante el conversor compartido de planificación.

## Revisión manual

1. Reprogramar una sesión, volver al listado y comprobar su nueva fecha/orden.
2. Corregir duración/fecha de una finalizada con resultados y comprobar Progreso.
3. Abrir/cancelar sin guardar: comprobar que la sesión no cambia.
4. Editar nombre/notas de una activa: comprobar que el cronómetro continúa.
5. Cerrar/reabrir la app y comprobar los cambios guardados.

## Validación del bloque

- `./kotlin test -p android`: 120 tests superados. Cubren fechas y duraciones
  inválidas, conservación de resultados/series/segundos, protección del tiempo
  de sesiones activas, progreso, fallo de escritura, reintento y doble pulsación.
- `./kotlin build -p android`: correcto; APK instalado conservando los datos.
- Comprobado en Android: crear sesión programada temporal, corregir duración
  de 30 a 45 minutos, guardar y reiniciar la app. Persistencia confirmada en
  Programadas; registro temporal eliminado al terminar. Otros recorridos de
  la lista manual siguen pendientes.
- iOS pendiente de CI cuando se autorice publicar este bloque.
