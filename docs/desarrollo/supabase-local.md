# Supabase para desarrollo

SWNL utiliza Supabase Auth. El servidor de desarrollo se ejecuta localmente con
Docker; los correos llegan al buzón Mailpit, sin enviarse a destinatarios reales.
El perfil deportivo se guarda en el dispositivo, separado por cuenta; no se
sincroniza con Supabase. Consulta [onboarding](onboarding.md).

## Requisitos

Docker Desktop abierto, Node.js/npm, Python 3, Android SDK/ADB y un emulador.
Ejecuta los comandos desde la raíz del repositorio.

## Linux

```bash
# Si utilizas el motor de Docker Desktop:
export DOCKER_HOST="unix://$HOME/.docker/desktop/docker.sock"
export PATH="$HOME/Android/Sdk/platform-tools:$PATH"
npx --yes supabase@3.2.0 start
python3 scripts/configure_supabase.py --local
adb -s emulator-5554 reverse tcp:54321 tcp:54321
adb -s emulator-5554 reverse tcp:45324 tcp:54324
./kotlin build -p android
adb -s emulator-5554 install -r build/tasks/_androidApp_buildAndroidDebug/gradle-project-debug.apk
adb -s emulator-5554 shell am start -n com.app.swnl/.MainActivity
```

Si utilizas Docker Engine en lugar de Desktop, omite `DOCKER_HOST` y comprueba
que tu usuario tiene acceso a ese motor. No arranques una segunda copia del
proyecto en otro motor sobre los mismos puertos.

## Windows (PowerShell)

Con Docker Desktop, ADB y el emulador disponibles:

```powershell
py scripts/start_dev.py --base-port 54320
.\kotlin.bat run -m androidApp
```

**Usa `--base-port 54320` con la configuración versionada actual.** Los puertos
están fijados en `supabase/config.toml`: el API usa 54321, Studio 54323 y Mailpit
54324. El valor predeterminado 45320 del script no coincide con ese archivo.
Sus variables de entorno no sustituyen los números literales del TOML. Si hay
conflictos, libera los puertos o configura de forma coherente el TOML, el script
y los túneles; no basta con cambiar únicamente `--base-port`.

## Direcciones y configuración

| Servicio | Ordenador | Android conectado por ADB |
| --- | --- | --- |
| API | http://127.0.0.1:54321 | http://127.0.0.1:54321 |
| Studio | http://127.0.0.1:54323 | Consultar desde el ordenador |
| Mailpit | http://127.0.0.1:54324 | http://127.0.0.1:45324 |

Repite los túneles ADB si reinicias el emulador. iOS Simulator usa
`http://localhost:54321`, sin ADB. Un iPhone físico necesita otra URL accesible.

`configure_supabase.py --local` copia solo la clave pública `sb_publishable_` al
cliente. Recompila si cambia. Nunca copies claves secretas, de administración ni
`service_role` a la app. Revisa los cambios de configuración antes de un commit.
No compartas la salida completa de `supabase status`, que contiene secretos
locales. Este servidor está destinado al desarrollo, no a producción.

## Probar la aplicación

1. Crea una cuenta y consulta su correo en Mailpit.
2. Abre el enlace `swnl://auth/confirm?...` en el dispositivo que tiene la app.
   Puedes leer Mailpit desde el navegador del emulador usando el túnel anterior.
3. Completa datos personales, objetivo y deporte.
4. Comprueba Inicio y Perfil. Reinicia para verificar la recuperación del perfil.
5. Cierra sesión e inicia de nuevo; no debe pedir otra vez el onboarding.
6. Solicita recuperar la contraseña y abre el nuevo correo en el dispositivo.

Si lees el correo en el ordenador, puedes abrir su enlace en Android con:

```bash
adb -s emulator-5554 shell am start -a android.intent.action.VIEW \
  -d 'swnl://auth/confirm?token_hash=TOKEN_DEL_CORREO&type=signup' com.app.swnl
```

Usa el enlace exacto; recuperación lleva `type=recovery`. Los enlaces son
credenciales de un solo uso: no los publiques ni los guardes en Git.

```bash
./kotlin test -p android
python3 scripts/check_authentication.py /ruta/al/adb emulator-5554
python3 scripts/check_navigation.py
```

El script de autenticación actual comprueba el **entorno**, no ejecuta por sí
solo todo el registro/login. El de navegación imprime una lista de comprobación
manual. Una salida correcta de esos scripts no equivale a una prueba funcional
completa. En macOS, ejecuta también `./kotlin test -p iosSimulatorArm64`.

## Detener sin borrar datos

```bash
npx --yes supabase@3.2.0 stop
```

Evita reiniciar la base con borrado de datos si quieres conservar tus cuentas.
La integración remota y la edición del perfil son bloques posteriores.
