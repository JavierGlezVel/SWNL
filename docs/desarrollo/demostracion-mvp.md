# Demostración y cierre del MVP

## Preparar el entorno Android

Requisitos: Python 3.11+, Node/npm, Docker, Android SDK y emulador arrancado.
Desde la raíz del proyecto, con Docker Desktop en Linux:

```bash
export DOCKER_HOST="unix://$HOME/.docker/desktop/docker.sock"
python3 scripts/start_dev.py
./kotlin run -m androidApp
```

Con Docker Engine, omitir `DOCKER_HOST`. En Windows usar `py` y `kotlin.bat`.
El script lee los puertos de `supabase/config.toml`, comprueba los servicios y
restablece los túneles del emulador. No instala ni actualiza la aplicación: eso
lo hace el comando Kotlin. Si Android Studio muestra una versión anterior,
comprobar la rama y volver a compilar/ejecutar desde este mismo directorio.

Mailpit en el ordenador: `http://127.0.0.1:54324`; en Android:
`http://127.0.0.1:45324`. Los enlaces de confirmación y recuperación deben
abrirse en el dispositivo donde está instalada SWNL. No compartir sus tokens.
Ver [autenticación local](supabase-local.md).

## Recorrido de demostración

Usar una cuenta de prueba propia. No borrar datos ni cambiar la contraseña de
una cuenta ajena para preparar la demostración.

1. Registrar una cuenta, confirmar desde Mailpit y completar el perfil. Cerrar y
   abrir la aplicación: debe recuperar la cuenta y el deporte elegido.
2. En gimnasio, crear una rutina con ejercicios y series. Empezar una sesión,
   registrar una serie y reiniciar: debe conservarse el entrenamiento activo.
   Terminarlo, añadir valoración y comprobar resultados en Inicio y Progreso.
3. En running, programar una sesión para mañana con fecha y hora. Reprogramarla
   y comprobar que conserva su identidad. Registrar/finalizar una sesión con
   distancia y revisar duración, ritmo y evolución.
4. Editar nombre, notas o duración de una sesión finalizada. Verificar que sus
   resultados y valoración siguen presentes y que las métricas se recalculan.
   En una activa, la edición no debe alterar el cronómetro.
5. En fútbol, registrar una sesión, finalizar y valorar por separado rendimiento,
   físico y técnica. Comprobar sus gráficas, editar y quitar una valoración sin
   cambiar las demás. Comprobar que los datos
   del deporte anterior siguen disponibles al volver a él.
6. Crear una meta, completar actividad que contribuya y revisar su progreso.
   Las sesiones programadas o activas no deben contar como completadas.
7. En Nutrición, elegir un día del calendario, añadir comida y agua; cambiar de
   día y regresar. Revisar totales, edición y eliminación con confirmación.
8. Cerrar sesión y entrar con otra cuenta de prueba: no debe mostrar los datos
   de la primera. Volver a la primera y verificar que se conservan.
9. Solicitar recuperación de contraseña en la cuenta de prueba, abrir el correo
   en Android, cambiarla y comprobar el acceso posterior.
10. En Progreso, registrar una medición de peso con fecha, editarla y comprobar
    la gráfica y su persistencia tras reiniciar. El historial es común a los deportes.
11. Aumentar el texto al 150 %, recorrer las cinco pestañas y activar TalkBack:
    comprobar nombres, orden de foco y acceso a editar, guardar y eliminar.

Registrar dispositivo, versión/commit, resultado y evidencia por paso. Una
lista de pasos no significa que se hayan ejecutado.

## Evidencia disponible y pendiente

La pasada final en curso está registrada en
[validación final](validacion-final.md), con resultados y límites por comprobación.

| Comprobación | Resultado registrado |
| --- | --- |
| Suite compartida/Android de edición | 128 tests locales superados tras añadir gráficas y peso; ver sus documentos. |
| Edición programada en Android | Sesión temporal creada, duración 30→45 min, reinicio y persistencia comprobados; sesión temporal eliminada. |
| Infraestructura local | `python3 scripts/start_dev.py` ejecutado sin indicar puertos: Docker, API Auth, Mailpit y túneles correctos. Ocho tests Python superados. Esto no valida el flujo completo de autenticación. |
| CI de edición | PR #22 integrada tras superar Gitflow, Android tests e iOS tests. |
| Texto ampliado Android | Navegación revisada al 100 % y 150 %; ver accesibilidad. |
| Recorrido completo anterior | Pendiente de una pasada final documentada; no confundir pruebas unitarias con pruebas de interfaz. |
| iOS manual | Pendiente en macOS/dispositivo Apple: enlaces, Keychain, reinicio y funciones principales. |
| Lectores de pantalla | Pendiente revisión auditiva de TalkBack y VoiceOver. |

## Comprobaciones automáticas

```bash
python3 -m unittest discover -s scripts/tests -v
./kotlin test -p android
```

En macOS también `./kotlin test -p iosSimulatorArm64`. Antes de integrar,
GitHub debe completar Gitflow, Android tests e iOS tests sobre la PR actual.
`check_authentication.py` comprueba infraestructura; `check_navigation.py`
imprime instrucciones manuales. Ninguno sustituye el recorrido anterior.

## Qué explicar en la defensa

- Kotlin Multiplatform comparte dominio, persistencia y UI; Android e iOS tienen
  integración propia para autenticación y almacenamiento seguro.
- Supabase local gestiona la autenticación. Room conserva los datos deportivos
  por cuenta en el dispositivo; no hay sincronización entre dispositivos.
- El núcleo común permite sesiones, metas y evolución; gimnasio añade series y
  rutinas, running añade distancia y ritmo, fútbol mantiene un diario básico.
- La nutrición utiliza entradas y objetivos manuales; no calcula recomendaciones
  médicas ni requiere una base externa de alimentos.
- GPS, mapas, smartwatch y nuevos deportes quedan fuera de esta versión.
- La configuración local no es un despliegue de producción. La publicación
  estable requiere acordar versión y cerrar la release mediante Gitflow.

Consultar [plan](../../PLAN_DESARROLLO.md), [edición](edicion-sesiones.md),
[metas](metas-deportivas.md), [rutinas](ejecucion-rutinas.md) y
[accesibilidad](accesibilidad-interfaz.md).

Para distribuir una APK independiente del ordenador, consultar [APK y servidor](apk-y-servidor.md).
