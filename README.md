# SWNL — Diario deportivo

SWNL significa **Sport With No Limits**.
La idea es tener un diario deportivo donde organizar entrenamientos, marcar metas
y consultar nuestra evolución sin depender de una aplicación distinta para cada deporte.

La primera versión se centra en **gimnasio, running y fútbol**. Está desarrollada
con Kotlin Multiplatform y comparte la interfaz y la lógica entre Android e iOS.

[Descargar APK de demostración 1.0.0](https://github.com/JavierGlezVel/SWNL/releases/download/v1.0.0/SWNL-1.0.0-demo.apk)

## Qué queremos conseguir

- Reunir la planificación y el registro de la actividad deportiva en un solo lugar.
- Permitir que cada persona elija su deporte y adapte su perfil y sus metas.
- Mostrar el progreso a partir de sesiones realizadas, sin mezclarlo con las programadas.
- Mantener un diario sencillo de entrenamientos, peso corporal, comidas y agua.

Está pensada para personas que quieren llevar un seguimiento personal de su actividad.
Los objetivos de nutrición los introduce cada usuario; la app no genera planes médicos
ni recomendaciones nutricionales personalizadas.

## Autores y aportaciones

| Integrante | Aportación |
| --- | --- |
| Javier González Velázquez | Desarrollo de código y uso y búsqueda de tecnologías esenciales para el desarrollo de la app. |
| Alberto González Hernández | Desarrollo de código y parte creativa para el desarrollo de ideas y flujo de la app. |

## Funcionalidades

- Registro, confirmación de correo, inicio y cierre de sesión y recuperación de contraseña.
- Perfil deportivo y preferencias de unidades por cuenta.
- Dashboard con resumen de la actividad y acceso a las secciones.
- Entrenamientos programados con fecha y hora, sesiones activas e historial.
- Finalización de sesiones y valoración posterior del rendimiento percibido.
- Gimnasio: rutinas, ejercicios y registro de series, repeticiones y peso.
- Running: duración, distancia y ritmo; fútbol: métricas y valoraciones deportivas.
- Metas deportivas y progreso con gráficos filtrables por métrica y periodo.
- Registro de peso corporal y nutrición con calendario.

Los datos deportivos se almacenan **localmente en el dispositivo y por cuenta**.
Supabase proporciona autenticación; no sincroniza los entrenamientos entre móviles.
Borrar los datos de la aplicación o desinstalarla puede eliminar el diario local.

## Capturas de la aplicación

Estas capturas muestran la bienvenida y las cinco secciones principales. En ellas
la cuenta todavía no tiene sesiones registradas, por lo que algunos resúmenes y
gráficos aparecen vacíos.

<table>
  <tr><th>Bienvenida</th><th>Inicio</th><th>Entrenamientos</th></tr>
  <tr>
    <td><img src="assets/screenshots/bienvenida.png" alt="Bienvenida con acceso al registro e inicio de sesión" width="240"></td>
    <td><img src="assets/screenshots/inicio.png" alt="Inicio con objetivo personal y resumen de actividad" width="240"></td>
    <td><img src="assets/screenshots/entrenamientos.png" alt="Entrenamientos con sesiones activas, programadas e historial" width="240"></td>
  </tr>
  <tr><th>Progreso</th><th>Nutrición</th><th>Perfil</th></tr>
  <tr>
    <td><img src="assets/screenshots/progreso.png" alt="Progreso con metas y filtros de métricas y periodos" width="240"></td>
    <td><img src="assets/screenshots/nutricion.png" alt="Diario de nutrición con selector de fecha y resumen del día" width="240"></td>
    <td><img src="assets/screenshots/perfil.png" alt="Perfil con datos personales, objetivo y deporte principal" width="240"></td>
  </tr>
</table>

## Arquitectura y tecnologías

Hemos separado las pantallas, el estado, las reglas de negocio y el acceso a datos
para que cada parte tenga una responsabilidad concreta. Las pantallas de Compose
observan el estado de los ViewModels; estos utilizan repositorios para consultar
y guardar la información. Las corrutinas permiten realizar las operaciones
asíncronas sin bloquear la interfaz.

Room guarda los datos deportivos y DataStore las preferencias. Supabase Auth se
encarga de las cuentas. El almacenamiento seguro de la sesión y la apertura de
los enlaces de autenticación tienen implementaciones específicas por plataforma.

```mermaid
flowchart TD
    UI[Pantallas Compose] --> VM[ViewModels y estado de pantalla]
    VM --> D[Modelos y reglas de dominio]
    VM --> R[Repositorios]
    R --> DB[Room: datos deportivos locales]
    R --> P[DataStore: preferencias]
    R --> A[Supabase Auth: cuentas]
    A --> S[Almacenamiento seguro Android / iOS]
```

| Ruta | Contenido |
| --- | --- |
| `androidApp/` | Aplicación Android, manifiesto y recursos del lanzador. |
| `iosApp/` | Aplicación iOS y proyecto Xcode. |
| `shared/src/app/` | Navegación compartida. |
| `shared/src/feature/` | Pantallas, ViewModels y estados por funcionalidad. |
| `shared/src/domain/` | Modelos y reglas de negocio. |
| `shared/src/data/` | Repositorios, Room y preferencias. |
| `shared/src/core/` | Autenticación, componentes y recursos comunes. |
| `shared/src@android/`, `shared/src@ios/` | Implementaciones de plataforma. |
| `shared/test/` | Tests compartidos. |
| `supabase/` | Configuración local y plantillas de correo. |
| `scripts/` | Configuración y comprobaciones del entorno. |

Versiones utilizadas para preparar la versión 1.0.0: Kotlin Toolchain **0.13.0**, Kotlin **2.4.20**,
Compose Multiplatform **1.12.1**, JDK **25**, Android SDK **37**, mínimo Android
**8.0 / API 26**. Las dependencias se declaran en los archivos `module.yaml`:
Room 3.0.3, SQLite 2.7.1, DataStore 1.2.1, Supabase Auth Kotlin 3.9.0,
Ktor 3.6.0, Coroutines 1.11.0, Serialization 1.11.0,
kotlinx-datetime 0.8.0-0.6.x-compat y Multiplatform Settings 1.3.0.

## Probar la APK en un teléfono Android

La APK de demostración se prepara como `entrega/SWNL-1.0.0-demo.apk`.
Es una compilación de depuración firmada para pruebas, no una publicación en Play Store.
Los binarios están excluidos de Git. Descarga la APK desde
[GitHub Releases](https://github.com/JavierGlezVel/SWNL/releases/tag/v1.0.0).

1. Copiar la APK al teléfono (Android 8.0 o posterior).
2. Abrirla y permitir la instalación desde esa aplicación de archivos cuando Android lo solicite.
3. Abrir SWNL y crear una cuenta con un correo accesible.
4. Abrir el correo de confirmación **en el teléfono donde está instalada SWNL**.
5. Completar el perfil y probar los recorridos indicados más abajo.

También se puede instalar por USB con depuración USB habilitada:

```bash
adb devices
adb install -r entrega/SWNL-1.0.0-demo.apk
```

La opción `-r` permite actualizar una instalación compatible conservando sus datos.
Si Android rechaza la firma, no desinstalar sin antes considerar los datos locales.
La APK usa Supabase remoto por HTTPS: **no necesita Docker ni el ordenador encendido**.
La autenticación y recuperación requieren conexión a Internet. Para restablecer la
contraseña, solicitar el correo desde la pantalla de acceso y abrir su enlace en el móvil.

## Compilar y ejecutar

Para compilar usamos los wrappers versionados `./kotlin` (Linux/macOS) o `kotlin.bat` (Windows).
La primera ejecución descarga las herramientas necesarias. Android requiere SDK,
licencias aceptadas y un emulador o teléfono conectado. No se usa un wrapper Gradle
como punto de entrada del proyecto.

```bash
git clone https://github.com/JavierGlezVel/SWNL.git
cd SWNL
./kotlin build -p android
./kotlin run -m androidApp
```

APK generada: `build/tasks/_androidApp_buildAndroidDebug/gradle-project-debug.apk`.
Si los recursos del lanzador parecen antiguos, ejecutar `./kotlin clean` antes de
recompilar. No es necesario borrar los datos de la aplicación.

Para iOS se necesita macOS en Apple Silicon y Xcode con el SDK y un simulador
instalados. La CI de la release se ejecutó en `macos-26`, con **Xcode 26.6
(build 17F113)**. Para reproducir esa validación usamos el destino `iosSimulatorArm64`:

```bash
./kotlin build -p iosSimulatorArm64
./kotlin run -m iosApp
```

También está disponible `iosApp/module.xcodeproj`. Un dispositivo iOS físico requiere
configurar la firma en Xcode. El entorno local de esta entrega es Linux. La validación automática de iOS se
realiza en GitHub Actions; todavía no hemos completado una prueba manual de iOS
ni preparado un IPA para distribuir.

## Autenticación y configuración

La configuración pública del cliente está en
`shared/src/core/auth/SupabaseConfiguration.kt`. Incluye la URL alojada y una clave
publishable, que está destinada al cliente. No incluir claves secretas, credenciales
SMTP ni claves de firma en el repositorio.

Para apuntar a otro proyecto, definir `SUPABASE_URL` y `SUPABASE_PUBLISHABLE_KEY`
en el entorno y ejecutar:

Ejemplo para Linux/macOS, con valores de ejemplo:

```bash
export SUPABASE_URL="https://TU_PROYECTO.supabase.co"
export SUPABASE_PUBLISHABLE_KEY="sb_publishable_TU_CLAVE_PUBLICA"
python3 scripts/configure_supabase.py
./kotlin build -p android
```

El script necesita Python 3.11 o posterior. Para probar la APK publicada no hace
falta ejecutar estos comandos ni crear otro proyecto de Supabase.

En Supabase, habilitar Email y confirmación de correo, permitir
`swnl://auth/confirm` y configurar un remitente SMTP verificado. Las plantillas
`supabase/templates/confirmation.html` y `supabase/templates/recovery.html`
entregan el token a la app mediante ese esquema. El proyecto de demostración usa
Supabase alojado y SMTP de Brevo. Las credenciales SMTP permanecen en el servidor.

Para desarrollo con Supabase local, consultar las opciones de
`python3 scripts/start_dev.py --help`; requiere Docker y Node/npm. El script
configura expresamente el cliente local. **No ejecutarlo para preparar la APK remota**,
ya que sustituye su configuración. Las cuentas locales y remotas son distintas:
registrar una cuenta remota no migra automáticamente los datos de otra cuenta local.

## Demostración sugerida

1. Registrarse, confirmar el correo y completar el perfil deportivo.
2. Programar una sesión, iniciarla, finalizarla y valorar su rendimiento.
3. En gimnasio, crear y ejecutar una rutina registrando las series realizadas.
4. En running, registrar distancia y tiempo; revisar el ritmo. Probar también fútbol.
5. Crear una meta y comprobar su progreso tras registrar actividad.
6. Registrar peso y una entrada de nutrición; cambiar de fecha con el calendario.
7. Consultar Progreso, cambiar la métrica y el periodo y ampliar el historial.
8. Cerrar y abrir la aplicación y comprobar la persistencia. Probar recuperación de contraseña.

Usar una cuenta de prueba propia. No se publica una contraseña compartida.

## Validación

```bash
./kotlin test -p android
python3 -m unittest discover -s scripts/tests -v
```

En macOS:

```bash
./kotlin test -p iosSimulatorArm64
```

Para la release 1.0.0 pasaron **133 tests Android y 8 tests Python** en el entorno
local. También pasaron Gitflow, Android tests e iOS tests en las PRs de publicación
[#26](https://github.com/JavierGlezVel/SWNL/pull/26) y retorno a develop
[#27](https://github.com/JavierGlezVel/SWNL/pull/27).

La APK se instaló y abrió en un emulador Android API 37. También se comprobó el
funcionamiento de los correos remotos de registro y recuperación. Los casos
manuales y las limitaciones se resumen al final de este documento. La CI de iOS
no sustituye una prueba manual en un dispositivo Apple.

## Versiones y entrega

La versión **1.0.1** actualiza este README y añade las capturas. No cambia el código
de la aplicación: la APK de demostración continúa siendo la **1.0.0**, disponible
en su release original.

### Aplicación 1.0.0

Repositorio: <https://github.com/JavierGlezVel/SWNL>.
El enlace para la entrega está también en `entrega/repositorio.txt`.
El repositorio es público y permite consultar el código y descargar los recursos de la release.

El flujo de publicación es feature → `develop` → `release/1.0.0` → `master`,
con integración de la release de vuelta a `develop`. Cada integración se realiza
por PR y merge commit tras superar Gitflow, Android tests e iOS tests.
La etiqueta **v1.0.0** identifica el commit final de producción. La GitHub Release
recoge el commit, las notas, la APK de demostración y su suma SHA-256.

La primera release corresponde al commit
[`7596e328bd417769cd64696a8278e671dfc79f30`](https://github.com/JavierGlezVel/SWNL/commit/7596e328bd417769cd64696a8278e671dfc79f30).
Las actualizaciones posteriores de documentación no modifican esa APK ni su etiqueta.

Durante el desarrollo hemos utilizado ramas y PRs para separar los bloques e
integrarlos progresivamente. Algunos ejemplos son la
[validación del MVP](https://github.com/JavierGlezVel/SWNL/pull/23), la
[validación final](https://github.com/JavierGlezVel/SWNL/pull/24) y la
[configuración remota e icono](https://github.com/JavierGlezVel/SWNL/pull/25).
No utilizamos issues ni hitos durante ese desarrollo; es una limitación de nuestra
organización que debemos mejorar en próximos proyectos.

Hemos reunido la documentación de uso en este README. Las guías y decisiones
anteriores se pueden consultar en
[el historial previo a la release](https://github.com/JavierGlezVel/SWNL/tree/d27fd76e6fb49624088b9f4bd5eb1f113d660cf9/docs).
La memoria académica se entrega por separado.

## Recursos, fuentes y uso de IA

El icono original está en `assets/branding/swnl-icon-source.png`. Se generó con
image_gen a petición del equipo y fue aprobado por el usuario: monograma SW/NL
minimalista en verde lima sobre fondo oscuro, sin símbolos ni texto adicional.
Los iconos Android e iOS son versiones redimensionadas de ese original.

Hemos utilizado Codex como apoyo al desarrollo de código, diagnóstico de errores,
preparación de pruebas y documentación. Entre las tareas realizadas con su ayuda
están la configuración de Supabase remoto, la preparación de la APK y la revisión
del flujo de sesiones. Los cambios se han comprobado mediante los tests y los
recorridos manuales descritos en este documento. La memoria amplía los ejemplos
de instrucciones, resultados y adaptaciones.

Dependencias principales y sus repositorios de origen (consultar sus licencias
para redistribución; este listado no otorga una licencia al código de SWNL):

- [Kotlin](https://github.com/JetBrains/kotlin) y [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform).
- [AndroidX: Room, SQLite, DataStore, Lifecycle y Navigation](https://android.googlesource.com/platform/frameworks/support/).
- [Supabase Kotlin](https://github.com/supabase-community/supabase-kt) y [Ktor](https://github.com/ktorio/ktor).
- [Coroutines](https://github.com/Kotlin/kotlinx.coroutines), [Serialization](https://github.com/Kotlin/kotlinx.serialization) y [Datetime](https://github.com/Kotlin/kotlinx-datetime).
- [Multiplatform Settings](https://github.com/russhwolf/multiplatform-settings).

Las capturas de este README son imágenes reales de nuestra aplicación facilitadas
por el equipo. Las dependencias mantienen sus propias licencias, disponibles en
los repositorios enlazados; no son código de nuestra autoría.

## Pruebas manuales y limitaciones

La validación del MVP en Android API 37 comprobó registro y recuperación local,
perfil, persistencia de sesiones activas tras reiniciar, finalización antes de
valorar, historial reducido y ampliable, peso y nutrición con edición y borrado.
También comprobó running (5 km en 30 minutos, ritmo 6:00 min/km), una meta de
sesiones, ejecución parcial de rutina (solo cuentan las series realizadas) y
valoraciones separadas de fútbol. También comprobamos la recepción de los correos remotos.

Falta ampliar la prueba de cambio entre cuentas, edición y eliminación de
sesiones/rutinas/metas, edición de valoraciones de fútbol y gráficos con varias
fechas. Siguen pendientes teléfono físico en otra red, iOS manual y lectores
de pantalla. Estos límites se mantienen aunque la suite automática esté en verde.

## Recursos gráficos

La interfaz utiliza tipografía del sistema e iconos vectoriales propios del proyecto.
Se conserva un recurso de Compose Multiplatform procedente de la plantilla inicial
en `shared/composeResources/drawable/compose-multiplatform.xml`.
El prompt original del monograma SWNL se conserva en
`assets/branding/prompt-icono.txt`.
