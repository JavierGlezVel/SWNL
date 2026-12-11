# APK y servidor de autenticación

La APK no incluye Docker. Docker ejecuta nuestro Supabase de desarrollo en el
ordenador. El acceso, registro y recuperación requieren un servidor accesible;
los datos deportivos se guardan en Room en el teléfono y no se sincronizan.

## Opción recomendada para distribuir la app

Usar un proyecto alojado de Supabase para que el teléfono acceda mediante HTTPS,
sin ordenador encendido ni túneles ADB. Docker queda para desarrollo local.
Antes de generar la versión distribuible:

1. Crear el proyecto de Supabase y obtener su URL HTTPS y clave pública
   `sb_publishable_...`. No utilizar claves secretas ni `service_role` en la app.
2. Configurar Auth y envío de correo mediante un proveedor SMTP. El servicio de
   correo predeterminado tiene restricciones y no es adecuado para usuarios
   externos en producción.
3. Configurar las URLs permitidas y adaptar las plantillas de confirmación y
   recuperación. La app actual procesa `swnl://auth/confirm?token_hash=...` con
   `type=signup` o `type=recovery`; las plantillas del repositorio están en
   `supabase/templates/`. Probar los enlaces desde el correo real en Android/iOS.
4. Configurar `SUPABASE_URL` y `SUPABASE_PUBLISHABLE_KEY` en el entorno y ejecutar
   `python3 scripts/configure_supabase.py` (sin `--local`). Revisar los valores
   públicos generados y recompilar. No ejecutar el arranque local para preparar
   esa compilación: volvería a generar la configuración local.
5. Probar registro, confirmación, acceso y recuperación con Docker apagado,
   sin túneles ADB y con el móvil en otra red. Verificar reinicio y persistencia.
6. Preparar firma y versión de release; conservar la clave de firma fuera de Git.
   La APK que instalamos durante desarrollo es de depuración, no la entrega firmada.

El proyecto alojado tiene usuarios distintos del servidor local. Los UUID de las
cuentas nuevas pueden cambiar: los datos locales de la cuenta de prueba no se
asocian automáticamente a otra cuenta con el mismo correo. Si se quieren trasladar,
hay que diseñar una migración/exportación explícita antes del cambio.

## Alternativa

Alojar Supabase con Docker en un servidor propio accesible por HTTPS. En ese caso
hay que mantener el servidor, actualizaciones, copias y correo; no depende del
Docker del portátil. Esta alternativa no se ha desplegado.

## Configuración del proyecto remoto

En el Dashboard de Supabase, crear o seleccionar el proyecto destinado a SWNL.
Conservar la contraseña de la base de datos en un gestor de contraseñas; no se
necesita para configurar el cliente móvil y no debe incluirse en el repositorio.

En Authentication:

- Mantener habilitado el proveedor Email y la confirmación de correo.
- En URL Configuration, configurar `swnl://auth/confirm` como Site URL y
  permitir ese mismo destino en Redirect URLs.
- En Email Templates, copiar `supabase/templates/confirmation.html` en
  Confirm signup y `supabase/templates/recovery.html` en Reset password.
  Estas plantillas entregan el `token_hash` a la app, que lo verifica con Auth.
  La plantilla predeterminada usa otro recorrido: no basta con cambiar la URL.
  El Dashboard del plan gratuito exige configurar SMTP antes de editar plantillas.
- Configurar SMTP para enviar confirmaciones y recuperación a usuarios externos.
  El servicio predeterminado solo permite destinatarios del equipo del proyecto
  y actualmente limita el envío a dos mensajes por hora. No añadir usuarios de
  la app al equipo administrativo para sortear esta restricción.
- Si el proveedor de correo ofrece seguimiento de enlaces, desactivarlo para
  que no reescriba los enlaces de autenticación.

Obtener la URL del proyecto y su clave **publishable**. Con esos dos valores
en `SUPABASE_URL` y `SUPABASE_PUBLISHABLE_KEY`, ejecutar desde la raíz:

```bash
python3 scripts/configure_supabase.py
./kotlin test -p android
./kotlin build -p android
./kotlin run -m androidApp
```

Los valores públicos generados son compartidos por Android e iOS. Las credenciales
SMTP, la contraseña de la base de datos y las claves secretas permanecen en el
servidor o en el gestor de contraseñas. No ejecutar `scripts/start_dev.py` para
esta compilación: ese script configura expresamente el servidor local.

Antes de cambiar de servidor, cerrar la sesión local desde Perfil. Las cuentas
del servidor local no se crean automáticamente en el remoto; registrarse en el
nuevo proyecto. Conservar los datos del dispositivo, sin desinstalar ni borrar
el almacenamiento de la app.

### Criterio de aceptación

Comprobar con una cuenta remota autorizada: registro y recepción real del correo,
confirmación desde el móvil, acceso, recuperación, cierre y nueva apertura de la
app. Repetir el acceso tras reiniciar el emulador sin túneles ADB y con Supabase
local detenido. En un teléfono físico, comprobar también desde otra red.
Registrar los resultados reales antes de dar el despliegue por terminado.

## Estado del paso a remoto (11 de diciembre de 2026)

- Organización y proyecto SWNL creados en el plan gratuito, región Irlanda.
- Proyecto: `ojetokjiatwazfcwbgcg`; URL:
  `https://ojetokjiatwazfcwbgcg.supabase.co`.
- URL y clave publishable configuradas en el cliente compartido.
- Site URL y redirección permitida: `swnl://auth/confirm`.
- Comprobados por HTTPS: `/auth/v1/health` y `/auth/v1/settings`, ambos HTTP 200;
  proveedor Email habilitado y confirmación de correo activa.
- `./kotlin test -p android`: 133 tests superados con la configuración remota.
  `./kotlin build -p android`: compilación correcta.
- SMTP Brevo guardado por el usuario: servidor `smtp-relay.brevo.com`, puerto
  587 y nombre de remitente SWNL. Credenciales solo en el panel de Supabase.
- Aplicadas las plantillas de confirmación y recuperación del repositorio,
  con asuntos en español y enlaces `swnl://auth/confirm`.
- APK remota instalada con `adb install -r`, conservando los datos. Retirado el
  túnel API local para la comprobación del servidor remoto.
- El usuario ha confirmado el funcionamiento de los correos de registro y
  recuperación tras verificar el remitente swnlapp@gmail.com en Brevo.
- Pendiente: repetir el recorrido completo en un teléfono físico y otra red;
  esta comprobación no se sustituye por la confirmación del usuario en el emulador.
- Las cuentas locales no se han migrado ni se ha borrado ningún dato deportivo.

## Fuentes

- [Supabase alojado frente a self-hosting](https://supabase.com/docs/guides/self-hosting).
- [Correo mediante SMTP](https://supabase.com/docs/guides/auth/auth-smtp).
- [URLs de redirección móvil](https://supabase.com/docs/guides/auth/redirect-urls).
