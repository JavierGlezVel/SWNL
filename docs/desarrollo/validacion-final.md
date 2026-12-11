# Validación final del MVP

## Pasada del 11 de diciembre de 2026

Código revisado: `6f439eb` en `features/validacion-mvp` (PR #23).
Integrado en `develop` mediante merge `743d6b6`. Gitflow, Android tests e iOS
tests superados en la ejecución de CI `48781701043` sobre esta revisión y su
integración con `develop`. El informe continúa en `features/validacion-final`.
Entorno: Linux, AVD `Medium_Phone_API_37.0`, Android 17/API 37,
Supabase local y conexión mediante túneles ADB.

### Comprobaciones ejecutadas

| Comprobación | Resultado |
| --- | --- |
| `./kotlin test -p android` | 133 tests superados, ninguno omitido ni fallido. |
| `python3 -m unittest discover -s scripts/tests` | 8 tests superados. |
| `./kotlin build -p android` | APK de depuración compilada correctamente. |
| `git diff --check` antes del commit | Correcto. |
| `scripts/check_authentication.py` | App instalada, dispositivo conectado, API Auth, Mailpit y ambos túneles accesibles. |
| Reinicio de SWNL | Recupera la cuenta, el perfil Fútbol y el dashboard. |
| Navegación | Abren Inicio, Entrenar, Progreso, Nutrición y Perfil. |
| Gráficas | Selector de fútbol con seis métricas; una gráfica deportiva visible. La valoración técnica sin registros muestra un estado vacío. |
| Peso corporal | Gráfica plegada inicialmente; controles de registro y despliegue visibles. |
| Historial de Progreso | Con una sesión muestra «Mostrando 1 de 1» y sus datos; no ofrece desplegar cuando no hay más de cinco. |
| Calendario de Nutrición | Selección del 10/12/2026 desde el calendario y retorno a hoy. Sin guardar comidas ni agua. |
| Programación | El asistente permite avanzar del tipo/nombre a fecha, hora local y duración. Borrador cancelado sin crear una sesión. |

La primera pasada no modificó los registros deportivos ni el perfil personal.
Después se cerró esa sesión y se creó una cuenta local de validación separada
(`swnl-validacion-20261211@example.test`) con datos ficticios. Su contraseña
aleatoria no se versiona. Las pruebas automáticas de repositorios/migraciones usan sus propios
datos temporales; no sustituyen las pruebas de interfaz.

### Recorrido con cuenta de prueba

- Registro desde la UI: llega el correo a Mailpit y la app pide confirmación.
- Enlace de confirmación abierto en Android: entra en el onboarding; completados
  sus tres pasos con un perfil ficticio de Fútbol. Inicio muestra cero sesiones,
  sin los registros de la cuenta personal anterior.
- Creada una sesión activa de Técnica; cierre forzado/reapertura de la app:
  conserva la sesión activa. No ofrece valorar antes de finalizar.
- Finalizada con confirmación: guarda 45 segundos reales frente a los 15 minutos
  previstos. Pasa de Activas a Historial.
- Guardados rendimiento 3/5, físico 4/5, técnica 2/5 y esfuerzo 7/10.
  El detalle muestra los resultados y las gráficas seleccionadas muestran,
  respectivamente, 3/5, 4/5 y 2/5, sin mezclar las tres valoraciones.
- Registro directo de una sesión pasada de 15 minutos: se añade al historial;
  no se convierte en una sesión activa.
- Con seis sesiones ficticias, Progreso muestra «Mostrando 5 de 6». Al desplegar
  el historial cambia a «6 de 6» y al contraer vuelve a «5 de 6». Los acumulados
  conservan seis sesiones en ambos estados; el recorte solo afecta al listado.
- Recuperación desde la UI: llega el correo a Mailpit, el enlace abre Nueva
  contraseña, se guarda una contraseña aleatoria distinta y se inicia sesión
  con ella. Recupera el perfil y las seis sesiones de la misma cuenta.
- Peso: registro de `75,5` kg con coma decimal y gráfica de un punto; edición a
  `76` kg sobre la misma fecha, sin crear otro registro. La gráfica se actualiza.
  Tras reiniciar conserva 76 kg. Eliminación confirmada: desaparece del listado.
- Nutrición: guardados 250 ml y un desayuno ficticio de 100 kcal, P 5 g,
  C 15 g y G 2 g. El día anterior muestra cero; al volver conserva los totales.
  Editar a 120 kcal recalcula el desayuno. Borrados comida y agua con confirmación:
  el diario vuelve a cero, sin entradas residuales.
- Cambio de Fútbol a Running: historial inicial vacío. Programado «Rodaje» para
  el 12/12/2026 a las 13:53, hora local; edición de duración prevista de 30 a 45
  minutos. El detalle conserva fecha, nombre y estado programado; Inicio sigue
  mostrando cero sesiones finalizadas y ninguna distancia registrada.
- Carrera finalizada de 30 minutos y 5 km: Inicio muestra una sesión, 5 km,
  30 minutos y 6:00 min/km. Meta de dos sesiones del 11 al 17 de diciembre:
  muestra `1 / 2`, excluyendo el rodaje programado y las sesiones de fútbol.
- Gimnasio: creada «Rutina prueba», Press 2 × 10 a 20 kg. Iniciada y marcada
  únicamente la primera serie. Tras reiniciar conserva `1 de 2`, repeticiones y
  carga. Finalizada con la segunda pendiente: Inicio muestra una sesión y 200 kg
  de volumen, excluyendo la serie no realizada. La gráfica de Press muestra 20 kg.
- Pérdida temporal del túnel API y reinicio: aparece «No hemos podido comprobar
  tu sesión», indicando que conserva la sesión guardada. Restaurado el túnel y
  pulsado Reintentar: vuelve al dashboard, con la cuenta y los 200 kg de volumen.

La app queda abierta con la cuenta de validación. Se mantienen sus sesiones,
rutina y meta como datos de prueba; las entradas temporales de peso y nutrición
ya se eliminaron mediante la interfaz. Para volver a la cuenta personal, cerrar
sesión desde Perfil e iniciar sesión con sus credenciales habituales.

### Pendientes de la pasada manual completa

- Regreso entre cuentas con datos para comprobar persistencia en ambos sentidos.
- Ampliar casos de edición/eliminación de sesiones, rutinas y metas desde la UI;
  el recorrido básico en los tres deportes, la ejecución por series y una meta
  de sesiones ya están comprobados.
- Editar y quitar valoraciones físicas/técnicas de fútbol desde la UI; el guardado
  inicial y las tres gráficas independientes ya se comprobaron. Ampliar la revisión
  visual con varias fechas; las agregaciones tienen cobertura automática.
- TalkBack y VoiceOver: revisión auditiva y orden de foco. La inspección del árbol
  de accesibilidad no equivale a usar un lector de pantalla.
- iOS manual en macOS o dispositivo Apple: autenticación, enlaces, Keychain,
  reinicios y recorridos principales. La CI no sustituye esta comprobación.

El calendario nativo usa el idioma del sistema (inglés en este emulador), mientras
los textos propios de SWNL están en español. Revisar también con el dispositivo
configurado en español durante la pasada de presentación.

La distribución fuera del ordenador requiere configurar Supabase remoto,
probar sin Docker/túneles y acordar versión y firma de la release; véase
[APK y servidor](apk-y-servidor.md). No se considera una entrega publicada.
