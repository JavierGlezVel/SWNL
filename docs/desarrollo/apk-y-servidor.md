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
Docker del portátil. No se ha desplegado ningún servicio ni contratado un plan.

## Fuentes

- [Supabase alojado frente a self-hosting](https://supabase.com/docs/guides/self-hosting).
- [Correo mediante SMTP](https://supabase.com/docs/guides/auth/auth-smtp).
- [URLs de redirección móvil](https://supabase.com/docs/guides/auth/redirect-urls).
