# Base local de entrenamientos

Segundo incremento de persistencia (fase 6), en
`features/persistencia-entrenamientos`.

## Alcance

Este bloque prepara Room para sesiones realizadas de gimnasio, running y fútbol.
No añade todavía un formulario ni conecta las cifras del dashboard. Se puede
revisar el comportamiento ejecutando los tests; la interfaz de registro será otro
bloque.

Cada sesión conserva un UUID, deporte, título, instante de inicio en milisegundos
UTC, duración en segundos y notas. El título admite hasta 120 caracteres y las
notas hasta 2000; no se permiten título vacío, duración no positiva ni identificador
inválido. El modelo representa una sesión realizada, no una rutina planificada.

## Organización

- `domain/model/TrainingSession.kt`: datos y validación de una sesión.
- `domain/repository/TrainingRepository.kt`: observar por deporte, buscar, guardar
  y borrar. Cada instancia queda vinculada a una cuenta.
- `data/training`: base Room, entidad, consultas y repositorio.
- `src@android/data/training`: archivo privado `training.db` e instancia única.
- `src@ios/data/training`: archivo en Application Support e instancia única.
- `rememberTrainingRepository(userId)`: punto de integración para las futuras
  pantallas; se debe usar con el identificador de la sesión autenticada.

La clave primaria combina cuenta y sesión. Todas las consultas filtran por cuenta;
ni la lectura ni el borrado reciben un propietario alternativo. Una sesión con el
mismo UUID en otra cuenta sigue siendo independiente. Los UUID se normalizan a
minúsculas. La observación ordena por fecha descendente y UUID para resolver
empates de forma estable.

Guardar utiliza un único `INSERT ... ON CONFLICT ... DO UPDATE`, de modo que una
sesión existente se actualiza sin duplicarla ni borrarla antes de insertar.
La operación es atómica. Las excepciones de almacenamiento se propagan al futuro
consumidor; no se presentan como listas vacías o guardados satisfactorios.

## Motor y esquema

Se utiliza Room 3.0.3 y SQLite Bundled 2.7.1 en Android e iOS, con generación KSP
configurada en `module.yaml`. No se introduce un proyecto Gradle independiente.

El esquema inicial tiene versión 1. El JSON generado en
`shared/schemas@android/com.app.swnl.data.training.TrainingDatabase/1.json` debe
versionarse junto con el código. KSP exporta a directorios diferentes por destino
para evitar escrituras simultáneas. Los esquemas iOS se generarán en macOS y deben
compararse con el Android antes de aceptar cambios de estructura.

No se habilita recreación destructiva. Los siguientes cambios de estructura
necesitarán subir la versión, definir migraciones y probar conservación de datos.
El perfil y la autenticación siguen en su almacenamiento seguro, y las unidades
siguen en DataStore. La base de actividad es SQLite local sin cifrado adicional ni
sincronización remota; el filtrado por cuenta corresponde a la capa de datos de
la aplicación.

## Pruebas

Las pruebas comunes usan Room real en memoria para verificar validación,
separación entre cuentas, filtrado por deporte, orden, actualización sin duplicados,
normalización de UUID, borrado y emisión de cambios. Android añade una prueba con
archivo temporal que cierra y vuelve a abrir la base y recupera la sesión.

Los tests Android locales se ejecutan en la JVM del ordenador. El artefacto
`sqlite-bundled-jvm` solo se incluye en tests y `HostSQLite` extrae su biblioteca
nativa al directorio temporal para configurar el cargador de AndroidX. Se usa
SQLite real de la misma versión; no se simulan las consultas. Este auxiliar no se
incluye en la aplicación.

Validado localmente: `./kotlin test -p android` ejecuta 54 tests satisfactorios,
sin fallos. Incluye las suites anteriores de autenticación, perfil, dashboard y
preferencias, además de las nuevas pruebas de Room.
`./kotlin build -p android` también termina correctamente; el APK incluye las
bibliotecas nativas SQLite de Android.
En macOS, ejecutar `./kotlin test -p iosSimulatorArm64` antes del merge de este
bloque. La CI de la PR de preferencias no valida Room.

Referencias: [Room con Kotlin Toolchain](https://kotlin-toolchain.org/latest/user-guide/builtin-tech/ksp/room/),
[Room multiplataforma](https://developer.android.com/kotlin/multiplatform/room).

## Diario básico (29 de noviembre de 2026)

El commit local `2c6e3cf` conserva la base de almacenamiento. Sobre él se añaden,
sin commit, `TrainingScreen` y `TrainingViewModel`, conectados a la pestaña Entrenar
con un repositorio por cuenta y un modelo por cuenta/deporte.

- Listado reactivo con carga, vacío, error y reintento.
- Formulario de sesión recién terminada: título (1–120 caracteres), duración
  (1–1440 minutos enteros) y notas opcionales (máximo 2000 caracteres).
- Inicio calculado desde el momento de guardado menos la duración; fechas UTC
  indicadas explícitamente. No permite aún registrar una fecha pasada arbitraria.
- Detalle y eliminación con confirmación; cancelar un formulario con contenido
  pide confirmar que se descarta el borrador.
- Los fallos de guardado conservan el formulario. Durante la escritura se
  bloquean acciones repetidas. El borrador vive en el ViewModel, no en disco:
  cerrar el proceso antes de guardar lo pierde.

Prueba manual propuesta: abrir Entrenar, registrar una sesión, comprobar su
detalle, reiniciar la app y comprobar persistencia, cancelar y confirmar el
borrado. Las métricas del dashboard y la edición de sesiones quedan pendientes.

Validación del diario: `./kotlin test -p android` supera 57 pruebas (3 nuevas del
ViewModel), incluidos errores, reintentos y pulsaciones repetidas. No había
emulador conectado para la comprobación visual. iOS pendiente de macOS/CI.
`./kotlin build -p android` también finaliza correctamente.

## Dashboard conectado al diario

Las pantallas del diario se conservan en el commit local `ca8d3ed`. El incremento
siguiente observa Room desde un DashboardViewModel por cuenta y deporte. Muestra
la sesión con inicio más reciente, el número de sesiones y la duración acumulada
de todo el historial local. Guardar o borrar actualiza las cifras mediante Flow.
Las fechas se presentan en UTC como en el diario. Carga y error se distinguen de
un historial vacío (0 sesiones y 0 minutos); se puede reintentar la consulta.
Distancia, ritmo, volumen, marcas y rendimiento siguen sin datos disponibles.

Validado con `./kotlin test -p android` (59 pruebas correctas),
`./kotlin build -p android` y `git diff --check`. Instalación actualizada en el
emulador conservando datos: Inicio muestra la sesión existente, 1 sesión y
60 minutos. Las pruebas nuevas comprueban altas/bajas, filtrado por deporte,
totales, última sesión y recuperación de errores. iOS pendiente de CI/macOS.

## Rendimiento percibido

El dashboard está guardado localmente en `73b6252`. La valoración se desarrolla
sobre ese commit, pendiente de revisión. Es opcional, de 1 (Muy mal) a 5 (Muy
bien), con opción explícita Sin valorar. Se recoge en el formulario y puede
modificarse o quitarse en el detalle; allí se guarda al seleccionar y los errores
conservan el valor confirmado anterior. No mide la intensidad del esfuerzo.

Room versión 2 añade `perceivedPerformance INTEGER` nullable mediante migración
1→2, sin borrar datos ni asignar valoraciones a registros antiguos. Se conserva
el esquema de versión 1 y se exporta el nuevo. La prueba de migración crea una
base con el esquema anterior, guarda una sesión, la abre con Room 2 y comprueba
conservación, valoración, reapertura y eliminación de la valoración.

El dashboard de los tres deportes calcula media aritmética (un decimal) y número
de sesiones valoradas de todo el historial local del deporte seleccionado.
Las sesiones sin valoración se excluyen; sin valoraciones se muestra ese estado.

Validación final: 61 tests Android correctos y compilación Android correcta.
Instalado en el emulador conservando la sesión existente; comprobado el dashboard
con una valoración de 4,0/5 y una sesión valorada. iOS queda pendiente de CI/macOS.

## Agenda, estados y gráfica

Rendimiento percibido guardado en `5ee2893` (local). El siguiente incremento
reorganiza Entrenar como menú con Entrenar ahora, Programar fecha y hora y Añadir
una sesión ya terminada. Un asistente de tres pasos permite elegir nombre,
fecha/hora y duración, y confirmar con notas opcionales.

La fecha se elige con calendario y la hora en formato 24 h, en la zona del
dispositivo. Se guarda el instante UTC; al cambiar de zona se muestra el mismo
instante en la nueva hora local. Se rechazan horas inexistentes en el cambio de
horario y fechas pasadas al programar. En una hora repetida por cambio horario
se usa la primera ocurrencia que resuelve kotlinx-datetime. No hay notificaciones.

Los estados son SCHEDULED, ACTIVE y COMPLETED. Una programada no se completa
por el paso del reloj: permanece pendiente hasta iniciarla. Empezar guarda el
inicio real; Finalizar solicita confirmación y guarda el tiempo transcurrido
(mínimo un segundo). La duración prevista se sustituye por la real al finalizar.
Las sesiones activas persisten al cerrar la app. No incluye pausa ni cronómetro
en pantalla. Añadir una sesión terminada mantiene la captura retrospectiva
básica anterior, calculando el inicio desde su duración.

La valoración solo se admite en COMPLETED, tanto en interfaz como en dominio y
ViewModel. El dashboard suma únicamente sesiones completadas. La gráfica muestra
las últimas diez sesiones valoradas en orden cronológico, eje 1–5 y etiquetas
textuales de fecha, título y valor para accesibilidad. La media corresponde a
todo el historial completado/valorado. Los puntos están separados por sesión,
no proporcionalmente al tiempo; una sola valoración aparece como un punto.

Room versión 3 añade status con valor inicial COMPLETED. Las migraciones 1→2→3
y 2→3 conservan títulos, notas, tiempos y valoraciones. Las sesiones previas ya
representaban entrenamientos terminados. No se usa migración destructiva.

Validación final del bloque: `./kotlin test -p android` supera 67 pruebas y
`./kotlin build -p android` compila correctamente. `git diff --check` sin errores.
Revisión en emulador: botón destacado, gráfica con la valoración anterior,
menú/categorías, asistente, apertura del calendario y entrada de hora/minutos.
La prueba visual usó un borrador sin guardarlo; las transiciones completas y las
migraciones se verificaron con tests. Instalación final conserva el historial.
iOS y su revisión visual siguen pendientes de macOS/CI.
