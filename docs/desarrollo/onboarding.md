# Onboarding y perfil deportivo de SWNL

## Objetivo

El onboarding permite configurar la experiencia deportiva
del usuario después de autenticarse en SWNL.

Cada usuario dispone de un perfil independiente, asociado
a su identificador único de Supabase.

## Datos del perfil

- Nombre.
- Edad.
- Altura.
- Peso.
- Objetivo deportivo.
- Deporte principal.

## Deportes disponibles

- Gimnasio.
- Running.
- Fútbol.

## Flujo de funcionamiento

1. El usuario inicia sesión.
2. La aplicación consulta su perfil local.
3. Si no existe, se muestra el onboarding.
4. El usuario introduce sus datos personales.
5. Selecciona su objetivo deportivo.
6. Selecciona su deporte principal.
7. La aplicación valida y guarda el perfil.
8. El usuario accede a la navegación principal.

Si el usuario ya dispone de un perfil, se recupera
directamente sin repetir el onboarding.

## Arquitectura

La implementación mantiene la separación entre modelos,
validaciones, interfaz y almacenamiento.

- domain/model: modelos del perfil.
- domain/validation: validación de datos.
- feature/onboarding: interfaz y lógica del onboarding.
- feature/profile: presentación y acceso al perfil.
- data/profile: repositorio de persistencia.

## Persistencia

El perfil se guarda localmente mediante almacenamiento
seguro, utilizando el identificador UUID de Supabase.

En Android se utiliza Android Keystore y cifrado AES-GCM.

En iOS se utiliza Keychain.

Los perfiles de distintas cuentas se mantienen separados.

Cerrar sesión no elimina el perfil deportivo.

## Gestión de errores

La aplicación diferencia entre:

- Perfil inexistente.
- Perfil disponible.
- Carga del perfil.
- Guardado del perfil.
- Error de lectura.
- Error de escritura.

Los errores permiten reintentar la operación.

Un error de lectura no se interpreta como un usuario nuevo.

## Entorno local de desarrollo

En Windows, con Docker Desktop y el emulador abiertos:

```powershell
py scripts/start_dev.py
```

Para ejecutar la aplicación:

```powershell
.\kotlin.bat run -m androidApp
```

Si existe un conflicto con los puertos:

```powershell
py scripts/start_dev.py --base-port 44320
```

Para detener Supabase conservando los datos:

```powershell
py scripts/start_dev.py --stop
```

Si se ha utilizado un puerto base alternativo, debe
indicarse el mismo valor al detener el entorno.

Mailpit desde el emulador:

http://127.0.0.1:45324

El entorno local utiliza credenciales de desarrollo.
No debe exponerse a redes no confiables ni utilizarse
como entorno de producción.

## Validación

Comprobaciones automáticas en Windows:

```powershell
.\kotlin.bat test -p android
.\kotlin.bat build
git diff --check
```

Comprobaciones funcionales:

- Validación de los datos personales.
- Selección de objetivo.
- Selección de deporte.
- Conservación de datos al retroceder.
- Guardado del perfil.
- Recuperación después de reiniciar la aplicación.
- Recuperación después de cerrar sesión.
- Separación de perfiles entre cuentas.
- Navegación entre las cinco secciones principales.

La validación de iOS en CI es obligatoria antes del merge.

## Limitaciones actuales

El perfil se guarda localmente en el dispositivo.

Todavía no existe sincronización de perfiles entre
distintos dispositivos mediante Supabase.

En Android, borrar los datos de la aplicación o
desinstalarla puede eliminar el perfil almacenado.

La persistencia de entrenamientos y otros datos deportivos
se desarrollará en fases posteriores.

La edición del perfil y las interfaces específicas de cada
deporte se abordarán posteriormente.