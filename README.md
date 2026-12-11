# SWNL — Sport With No Limits

SWNL es un diario deportivo para organizar entrenamientos, marcar metas y consultar
nuestra evolución. Queremos reunir el seguimiento de **gimnasio, running y fútbol**
en una aplicación sencilla, adaptada al deporte de cada persona.

La hemos desarrollado con Kotlin Multiplatform para compartir interfaz y lógica
entre Android e iOS.

## Autores

- **Javier González Velázquez:** desarrollo de código y búsqueda e integración de tecnologías.
- **Alberto González Hernández:** desarrollo de código, ideas y diseño del flujo de la aplicación.

## Qué permite hacer

- Crear una cuenta, iniciar sesión y recuperar la contraseña.
- Configurar el perfil deportivo con foto, objetivos y unidades.
- Programar entrenamientos, iniciar sesiones y consultar el historial.
- Crear rutinas de gimnasio y registrar series, repeticiones y peso.
- Registrar carreras y sesiones de fútbol con sus métricas y valoraciones.
- Consultar metas y gráficas de progreso por periodo.
- Llevar un registro de peso corporal, comidas y agua.

Los datos deportivos y la foto de perfil se guardan **en el dispositivo, separados por cuenta**.
No se sincronizan entre móviles. Supabase gestiona la autenticación por Internet;
la aplicación publicada no necesita Docker ni un ordenador encendido.

## Capturas

Capturas de la interfaz de SWNL para la release **1.1.2**.

<table>
  <tr><th>Bienvenida</th><th>Inicio</th><th>Entrenamientos</th></tr>
  <tr>
    <td><img src="assets/screenshots/bienvenida.png" alt="Bienvenida con el logo de SWNL y acceso al registro e inicio de sesión" width="240"></td>
    <td><img src="assets/screenshots/inicio.png" alt="Inicio con el logo de SWNL, objetivo personal y resumen de actividad" width="240"></td>
    <td><img src="assets/screenshots/entrenamientos.png" alt="Entrenamientos con sesiones activas, programadas e historial" width="240"></td>
  </tr>
  <tr><th>Progreso</th><th>Nutrición</th><th>Perfil</th></tr>
  <tr>
    <td><img src="assets/screenshots/progreso.png" alt="Progreso con metas y filtros de métricas y periodos" width="240"></td>
    <td><img src="assets/screenshots/nutricion.png" alt="Diario de nutrición con selector de fecha y resumen del día" width="240"></td>
    <td><img src="assets/screenshots/perfil.png" alt="Perfil con opción para añadir foto, datos personales y objetivo deportivo" width="240"></td>
  </tr>
</table>

## Tecnologías y estructura

Usamos **Kotlin Multiplatform y Compose** para la aplicación, **Room** para los datos,
**DataStore** para las preferencias y **Supabase Auth** para las cuentas. Los correos
se envían mediante Brevo. Las corrutinas permiten realizar operaciones asíncronas.

Las pantallas observan el estado de los ViewModels, que utilizan repositorios para
acceder a los datos. Las reglas de negocio están separadas de la interfaz.

- `androidApp/`: aplicación y recursos Android.
- `iosApp/`: aplicación y proyecto Xcode.
- `shared/`: pantallas, ViewModels, dominio, repositorios y tests compartidos.
- `supabase/` y `scripts/`: configuración de autenticación y herramientas de desarrollo.

Entorno utilizado: Kotlin Toolchain **0.13.0**, Kotlin **2.4.20**, Compose **1.12.1**,
JDK **25** y Android SDK **37**. La app requiere Android **8.0 / API 26** o posterior.
Las dependencias y sus versiones están declaradas en los archivos `module.yaml`.

## Ejecutar el proyecto

### Android

Necesitas el Android SDK con sus licencias aceptadas y un emulador o móvil conectado.
Desde la raíz del proyecto:

```bash
./kotlin build -p android
./kotlin run -m androidApp
```

En Windows utiliza `kotlin.bat` en lugar de `./kotlin`. El wrapper descarga las
herramientas necesarias en la primera ejecución. La APK generada queda en
`build/tasks/_androidApp_buildAndroidDebug/gradle-project-debug.apk`.

También puedes instalar la [APK de SWNL 1.1.2](https://github.com/JavierGlezVel/SWNL/releases/download/v1.1.2/SWNL-1.1.2.apk)
o consultar la [release 1.1.2](https://github.com/JavierGlezVel/SWNL/releases/tag/v1.1.2).
Para crear una cuenta, abre el correo de confirmación en el móvil donde instalaste SWNL.

### iOS

Necesitas macOS en Apple Silicon, Xcode y un simulador. La CI se ha validado con
macOS 26 y **Xcode 26.6 (17F113)**.

```bash
./kotlin build -p iosSimulatorArm64
./kotlin run -m iosApp
```

El proyecto Xcode está en `iosApp/module.xcodeproj`. Para un dispositivo físico
hay que configurar la firma. La prueba manual de iOS sigue pendiente.

### Configurar otro proyecto de Supabase

La configuración pública está en `shared/src/core/auth/SupabaseConfiguration.kt`.
Para sustituirla, con Python 3.11 o posterior:

```bash
export SUPABASE_URL="https://TU_PROYECTO.supabase.co"
export SUPABASE_PUBLISHABLE_KEY="sb_publishable_TU_CLAVE_PUBLICA"
python3 scripts/configure_supabase.py
```

En Supabase, habilita Email, configura SMTP con un remitente verificado, permite
`swnl://auth/confirm` y utiliza las plantillas de `supabase/templates/`.
No incluyas contraseñas ni claves privadas en el repositorio. Recompila tras cambiar
la configuración. Para desarrollo local con Docker y Node/npm, consulta
`python3 scripts/start_dev.py --help`; ese script cambia la app al servidor local.

## Pruebas

```bash
./kotlin test -p android
python3 -m unittest discover -s scripts/tests -v
# En macOS:
./kotlin test -p iosSimulatorArm64
```

La validación local incluye **137 tests Android y 8 tests Python**. GitHub Actions
comprueba Android e iOS antes de integrar cambios. Hemos probado los recorridos
principales en un emulador Android API 37; quedan por ampliar las pruebas en móviles
físicos, iOS y lectores de pantalla.

## Recursos y herramientas

Hemos utilizado Codex como apoyo al código, las pruebas y la documentación. El logo
se generó con image_gen y su prompt está en `assets/branding/prompt-icono.txt`.
Las capturas son de nuestra aplicación; el recurso de Compose que queda en
`shared/composeResources/` procede de la plantilla inicial.

Fuentes de las dependencias, con sus respectivas licencias:
[Kotlin](https://github.com/JetBrains/kotlin),
[Compose](https://github.com/JetBrains/compose-multiplatform),
[AndroidX](https://android.googlesource.com/platform/frameworks/support/),
[Supabase Kotlin](https://github.com/supabase-community/supabase-kt),
[Ktor](https://github.com/ktorio/ktor),
[Coroutines](https://github.com/Kotlin/kotlinx.coroutines),
[Serialization](https://github.com/Kotlin/kotlinx.serialization),
[Datetime](https://github.com/Kotlin/kotlinx-datetime) y
[Multiplatform Settings](https://github.com/russhwolf/multiplatform-settings).
