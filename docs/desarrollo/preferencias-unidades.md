# Preferencias de unidades por cuenta

Primer incremento de la fase 6, en `features/preferencias-unidades`.

## Cómo probarlo

1. Inicia sesión y abre Perfil.
2. Desplázate hasta Unidades y elige métricas (cm/kg) o imperiales (in/lb).
3. Vuelve a los datos de altura y peso: cambian al confirmar el guardado.
4. Cierra y abre la app: se conserva la elección.
5. Otra cuenta conserva su propia preferencia; una cuenta sin preferencia usa cm/kg.

La selección afecta a la presentación de altura y peso en Perfil. El onboarding
sigue solicitando cm y kg, indicados en sus campos. Los datos del perfil permanecen
en esas unidades; no se reescriben al cambiar la presentación. Distancia, ritmo y
cargas de entrenamientos se incorporarán cuando existan sus módulos.

## Implementación

- `domain/model/UnitSystem.kt`: conversión y redondeo a una cifra decimal.
- `data/preferences/UnitsRepository.kt`: contrato y almacenamiento con DataStore
  Preferences 1.2.1; una clave por UUID de usuario dentro de `swnl.preferences_pb`.
- `src@android/data/preferences`: instancia única por proceso en el directorio
  privado de archivos de la aplicación, usando el contexto de aplicación.
- `src@ios/data/preferences`: instancia única en Application Support.
- `feature/profile/UnitsViewModel.kt`: carga, guardado y errores por cuenta.
- `feature/profile/UnitsPreference.kt`: selección accesible mediante botones de
  opción; controles desactivados durante la carga o escritura.

DataStore se usa exclusivamente para preferencias. El perfil y las credenciales
siguen en su almacenamiento seguro actual. No se duplica el estado del onboarding
ni el deporte en DataStore: hoy el perfil es su fuente de información.

La interfaz confirma el cambio solo después de escribirlo. Un error al cargar no
se interpreta como preferencia nueva; muestra Reintentar. Un error de escritura
conserva la selección anterior. Los archivos dañados y valores no compatibles
producen un error sin restablecer silenciosamente los datos.

Las preferencias son locales a este dispositivo. No hay sincronización remota ni
migración del perfil en este bloque. Room para datos estructurados de actividad
es el siguiente incremento de persistencia.

## Validación

Las pruebas compartidas cubren conversiones, lectura fallida y reintento,
confirmación tras guardar, pulsaciones repetidas, fallo de escritura y separación
de cuentas. Las pruebas Android usan DataStore real en un directorio temporal y
comprueban recuperación tras cerrar/reabrir, separación por UUID y conservación
de un archivo dañado.

Validado sobre `develop` después de integrar la PR #13:

- `./kotlin test -p android`: 49 tests correctos, sin fallos.
- `./kotlin build -p android`: compilación satisfactoria.
- Emulador Android: cambio cm/kg → in/lb, presentación de las unidades,
  persistencia tras detener y reabrir el proceso y vuelta a cm/kg comprobados.
  La preferencia de prueba quedó restaurada a métricas.

La separación de cuentas y los fallos de almacenamiento están cubiertos por
pruebas automatizadas; no se ha realizado un cambio manual de cuenta en esta
revisión. Quedan pendientes lector de pantalla y tamaños de texto ampliados.

La compilación y los tests iOS deben ejecutarse en macOS/CI antes del merge de este
bloque. La validación iOS de la PR del dashboard no valida estas nuevas preferencias.

Referencia: [DataStore para Kotlin Multiplatform](https://developer.android.com/kotlin/multiplatform/datastore).
