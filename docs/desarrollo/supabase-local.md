# Supabase para desarrollo

Supabase puede ejecutarse en tu ordenador con Docker o alojarse en la nube. Este
bloque utiliza **Supabase local**: no requiere una cuenta, facturación ni SMTP externo.
Docker debe estar abierto mientras se use la autenticación de la app.

## Arranque

Requisitos: Docker, Node.js/npm y el SDK Android del proyecto. Desde la raíz:

```bash
# Solo si utilizas Docker Desktop en Linux y tu contexto no es el predeterminado:
export DOCKER_HOST="unix://$HOME/.docker/desktop/docker.sock"
npx --yes supabase@3.2.0 start
python3 scripts/configure_supabase.py --local
adb -s emulator-5554 reverse tcp:54321 tcp:54321
./kotlin build -p android
```

La primera ejecución descarga las imágenes. `supabase/config.toml` fija el
proyecto, la confirmación de correo y la política mínima de 8 caracteres.
El script copia exclusivamente la clave **pública** `sb_publishable_` en
`SupabaseConfiguration.kt`; vuelve a ejecutarlo si recreas el proyecto local.
No copies las claves `SECRET_KEY`, `SERVICE_ROLE_KEY`, `JWT_SECRET` ni credenciales
administrativas a la aplicación. No compartas la salida completa de `supabase status`.
La clave pública no otorga permisos de administración.

- API en el ordenador: http://127.0.0.1:54321
- Studio para inspeccionar usuarios locales: http://127.0.0.1:54323
- Buzón Mailpit de pruebas: http://127.0.0.1:54324
- Android accede a `127.0.0.1:54321` mediante el túnel `adb reverse` anterior.
  Repite el comando si reinicias el emulador o desconectas el dispositivo.
- iOS Simulator utiliza `localhost`.

Un Android físico conectado por ADB puede usar el mismo túnel cambiando el número
de serie. Para un iPhone físico se requiere una URL accesible desde su red. Android permite HTTP solo para los hosts locales
indicados en su configuración de red; el resto requiere HTTPS. iOS permite red
local mediante ATS. El acceso a un proyecto alojado siempre debe usar HTTPS.

Para detener los contenedores conservando sus datos:

```bash
npx --yes supabase@3.2.0 stop
```

## Probar el flujo a mano

1. Crea una cuenta desde la app. No se permite entrar antes de confirmar el correo.
2. Abre Mailpit y el correo de confirmación. El enlace debe abrirse en el dispositivo
   que tiene SWNL. En Android, si lees el correo en el ordenador, copia el enlace y
   ejecútalo en el emulador (con las comillas para conservar `&`):

   ```bash
   adb -s emulator-5554 shell am start -a android.intent.action.VIEW \
     -d 'swnl://auth/confirm?token_hash=TOKEN_DEL_CORREO&type=signup' com.app.swnl
   ```

3. Reinicia la app: debe restaurar la sesión mediante el servidor.
4. En Perfil, cierra sesión. Atrás no debe volver a mostrar las pestañas.
5. Solicita recuperación. Abre el enlace del correo, ahora con `type=recovery`.
   Debe aparecer Nueva contraseña, sin acceso a Inicio. Después del cambio se
   vuelve al login; comprueba que la contraseña anterior deja de funcionar.
6. Reutiliza un enlace ya consumido: debe mostrar un error y permitir solicitar otro.

Los enlaces no contienen contraseñas. Son credenciales temporales de un solo uso:
no los guardes en el repositorio ni los publiques. Las plantillas usan `TokenHash`;
la app envía el token a Supabase para verificarlo, nunca acepta una identidad por
el mero hecho de abrir un enlace. El esquema `swnl://` es apropiado para desarrollo;
antes de publicar se deben preparar enlaces verificados asociados a un dominio.

## Código y sesión

- `AuthRepository`: contrato y estados; sin tipos del proveedor en el dominio.
- `SupabaseAuthRepository`: SDK `supabase-kt` 3.9.0 y motores Ktor 3.6.0.
  Android requiere API 26 o superior, conforme al mínimo del SDK.
- `AuthViewModel`: validación, carga, mensajes y bloqueo de envíos duplicados.
- `AuthScreen`: login, registro, confirmación, recuperación y nueva contraseña.
- `AppNavigation`: solo crea las pestañas cuando hay una sesión autenticada.

Las contraseñas permanecen únicamente en memoria mientras se edita un formulario.
Los tokens persistidos se cifran con AES-GCM y Android Keystore, fuera de las
copias de seguridad; en iOS se guardan en Keychain. El SDK renueva la sesión y
los errores de renovación bloquean el contenido hasta comprobarla de nuevo.
La recuperación usa otro cliente sin persistencia: no puede convertirse en
acceso a Inicio. Si se mata la app durante la recuperación ya verificada, solicita
un enlace nuevo; no se persiste esa sesión temporal.

Un fallo de conexión al restaurar conserva la sesión guardada y ofrece reintento.
El cierre de sesión requiere que Supabase confirme la operación; si falla, se
muestra un error sin afirmar que se haya cerrado. El onboarding deportivo todavía
corresponde a la fase 4; no se simula un perfil completado.

## Verificación

```bash
./kotlin test -p android
./kotlin build -p android
# Tras instalar el APK y dejar la app sin sesión:
python3 scripts/check_authentication.py /ruta/al/adb emulator-5554
# Solo navegación, partiendo de una sesión real abierta (termina cerrándola):
python3 scripts/check_navigation.py /ruta/al/adb emulator-5554
```

El smoke test crea una cuenta desechable `swnl-test-…@example.com` en el proyecto
local y consume sus correos de Mailpit. No borra cuentas ni datos existentes.
Los tests unitarios usan dobles de repositorio exclusivamente en el código de test.
Desde Linux, iOS queda pendiente de `./kotlin test -p iosSimulatorArm64` en macOS y
de probar sus enlaces y Keychain en un simulador. No integrar la rama hasta que
pasen Gitflow, Android tests e iOS tests sobre la PR actual.

## Resultado de esta implementación (22 de noviembre de 2026)

- `./kotlin test -p android`: 17 tests correctos (14 de autenticación y 3 existentes).
- `./kotlin build -p android`: correcto; APK instalado en `emulator-5554`.
- `scripts/check_authentication.py`: correcto contra Supabase local, sin dobles de
  autenticación. Incluye confirmación con arranque en frío, restauración de sesión,
  comprobación de almacenamiento cifrado, navegación y cierre, credenciales
  incorrectas, recuperación con la app abierta, cambio de contraseña, rechazo de
  la contraseña anterior, nuevo acceso y rechazo del enlace consumido.
- `scripts/check_navigation.py`: correcto, ejecutado dentro del smoke test.
- `git diff --check`, configuración TOML/XML y sintaxis Python: correctos.
- Revisión visual del formulario de registro en el emulador: realizada.
- iOS: implementación preparada, pero compilación, tests, enlaces y Keychain
  pendientes de macOS/CI. No se afirma validación de esa plataforma desde Linux.

Durante la prueba se detectó que `10.0.2.2` agotaba el tiempo de espera hacia Docker
Desktop en este equipo. La conexión comprobada utiliza `adb reverse` y localhost.
Las cuentas de prueba permanecen únicamente en la base local y pueden eliminarse
desde Studio. La app termina sin sesión abierta.

## Si después se elige un proyecto alojado

Configura confirmación de correo, mínimo 8 caracteres y las dos plantillas de
`supabase/templates/` en ese proyecto. Prepara SMTP para destinatarios ajenos al
equipo. La configuración pública puede generarse así:

```bash
SUPABASE_URL=https://TU_PROYECTO.supabase.co \
SUPABASE_PUBLISHABLE_KEY=sb_publishable_TU_CLAVE \
python3 scripts/configure_supabase.py
```

No se ha creado ni contratado ningún proyecto alojado en este bloque.
