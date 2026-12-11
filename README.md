# SWNL — Diario deportivo

SWNL es una aplicación Kotlin Multiplatform para organizar entrenamientos,
metas y hábitos deportivos. Comparte interfaz y lógica entre Android e iOS.
La versión inicial prevista para la entrega es **1.0.0** (grupo **P18**).

## Autores y aportaciones

| Integrante | Aportación declarada |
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

## Arquitectura y tecnologías

La interfaz Compose utiliza ViewModels y estados de pantalla. La lógica de dominio
se separa de los repositorios y de la persistencia. Las implementaciones específicas
de plataforma resuelven almacenamiento seguro, base de datos y enlaces de autenticación.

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

Versiones de esta preparación: Kotlin Toolchain **0.13.0**, Kotlin **2.4.20**,
Compose Multiplatform **1.12.1**, JDK **25**, Android SDK **37**, mínimo Android
**8.0 / API 26**. Las dependencias se declaran en los archivos `module.yaml`:
Room 3.0.3, SQLite 2.7.1, DataStore 1.2.1, Supabase Auth Kotlin 3.9.0,
Ktor 3.6.0, Coroutines 1.11.0, Serialization 1.11.0,
kotlinx-datetime 0.8.0-0.6.x-compat y Multiplatform Settings 1.3.0.

## Probar la APK en un teléfono Android

La APK de demostración se prepara como `entrega/SWNL-1.0.0-demo.apk`.
Es una compilación de depuración firmada para pruebas, no una publicación en Play Store.
Los binarios están excluidos de Git; se adjuntarán como recursos de la release.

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

Usar los wrappers versionados `./kotlin` (Linux/macOS) o `kotlin.bat` (Windows).
La primera ejecución descarga las herramientas necesarias. Android requiere SDK,
licencias aceptadas y un emulador o teléfono conectado. No se usa un wrapper Gradle
como punto de entrada del proyecto.

```bash
./kotlin build -p android
./kotlin run -m androidApp
```

APK generada: `build/tasks/_androidApp_buildAndroidDebug/gradle-project-debug.apk`.
Si los recursos del lanzador parecen antiguos, ejecutar `./kotlin clean` antes de
recompilar. No es necesario borrar los datos de la aplicación.

Para iOS se necesita macOS y Xcode con el SDK y simulador instalados:

```bash
./kotlin build -p iosSimulatorArm64
./kotlin run -m iosApp
```

También está disponible `iosApp/module.xcodeproj`. Un dispositivo iOS físico requiere
configurar la firma en Xcode. Esta preparación se realiza en Linux: no acredita una
prueba manual de iOS ni genera un IPA para distribuir.

## Autenticación y configuración

La configuración pública del cliente está en
`shared/src/core/auth/SupabaseConfiguration.kt`. Incluye la URL alojada y una clave
publishable, que está destinada al cliente. No incluir claves secretas, credenciales
SMTP ni claves de firma en el repositorio.

Para apuntar a otro proyecto, definir `SUPABASE_URL` y `SUPABASE_PUBLISHABLE_KEY`
en el entorno y ejecutar:

```bash
python3 scripts/configure_supabase.py
./kotlin build -p android
```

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

La validación anterior del MVP registró 133 tests Android y 8 tests Python,
y pruebas manuales en un emulador Android API 37. El usuario ha confirmado el
funcionamiento de los correos remotos de registro y recuperación. Falta repetir
el recorrido completo en un teléfono físico y otra red, además de la validación
manual en iOS y con TalkBack/VoiceOver. Las comprobaciones de una revisión anterior
no sustituyen la CI del commit que finalmente se entregue.

## GitHub y entrega 1.0.0

Repositorio: <https://github.com/JavierGlezVel/SWNL>.
El enlace para la entrega está también en `entrega/repositorio.txt`.
El repositorio es público y permite consultar el código y descargar los recursos de la release.

El flujo de publicación es feature → `develop` → `release/1.0.0` → `master`,
con integración de la release de vuelta a `develop`. Cada integración se realiza
por PR y merge commit tras superar Gitflow, Android tests e iOS tests.
La etiqueta **v1.0.0** debe señalar el commit final de producción; la GitHub Release
incluirá ese commit, notas, APK y suma SHA-256. Todavía no está publicada.

Antes del merge de la release a `master`, se consolidará la documentación y se
eliminarán los Markdown del proyecto salvo este README y AGENTS, según la petición
del equipo. Se conservará el historial de Git. La memoria PDF tendrá los diez
apartados del enunciado e identificará SWNL y P18 sin nombres de integrantes.

En la revisión actual no hay issues, milestones ni releases en GitHub. No se deben
inventar registros retrospectivos: describir el proceso real y enlazar los commits
y PRs existentes. Quedan por incorporar capturas reales a esta presentación y
terminar la memoria, las evidencias y la publicación de la versión.

## Recursos, fuentes y uso de IA

El icono original está en `assets/branding/swnl-icon-source.png`. Se generó con
image_gen a petición del equipo y fue aprobado por el usuario: monograma SW/NL
minimalista en verde lima sobre fondo oscuro, sin símbolos ni texto adicional.
Los iconos Android e iOS son versiones redimensionadas de ese original.

Se utilizó Codex como apoyo al desarrollo, diagnóstico, pruebas y documentación.
La memoria debe detallar ejemplos reales, adaptaciones y comprobaciones, sin
atribuir validación humana o de plataforma que no se haya realizado.

Dependencias principales y sus repositorios de origen (consultar sus licencias
para redistribución; este listado no otorga una licencia al código de SWNL):

- [Kotlin](https://github.com/JetBrains/kotlin) y [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform).
- [AndroidX: Room, SQLite, DataStore, Lifecycle y Navigation](https://android.googlesource.com/platform/frameworks/support/).
- [Supabase Kotlin](https://github.com/supabase-community/supabase-kt) y [Ktor](https://github.com/ktorio/ktor).
- [Coroutines](https://github.com/Kotlin/kotlinx.coroutines), [Serialization](https://github.com/Kotlin/kotlinx.serialization) y [Datetime](https://github.com/Kotlin/kotlinx-datetime).
- [Multiplatform Settings](https://github.com/russhwolf/multiplatform-settings).

La revisión final de fuentes y licencias y las capturas para la memoria siguen
pendientes; no se considera cerrada la entrega académica solo por disponer de una APK.
