# Supabase para desarrollo

SWNL utiliza Supabase para la autenticación.

Durante el desarrollo puede utilizarse Supabase local mediante Docker. Esto permite
probar registro, confirmación de correo, inicio de sesión, recuperación de contraseña
y sesiones sin depender de un servicio externo.

## Requisitos

Para ejecutar Supabase local se necesita:

- Docker Desktop;
- Node.js y npm;
- Python;
- Android SDK y ADB;
- un emulador Android.

En Windows se utiliza PowerShell.

## Arrancar Supabase

Desde la raíz del proyecto:

```powershell
npx --yes supabase@3.2.0 start