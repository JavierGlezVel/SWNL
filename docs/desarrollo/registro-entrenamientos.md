# Registro local de entrenamientos

> Este documento describe el bloque original de Alberto. Para el estado combinado
> con agenda, edición, hora local e importación, consulta [integración](integracion-entrenamientos.md).

Bloque posterior a la base de Room y DataStore. La pantalla Entrenar usa el deporte
principal y el UUID de la cuenta autenticada para guardar y consultar sesiones.

- Gimnasio: tres plantillas editables, ejercicios libres, series, repeticiones,
  carga en kg y volumen total. Una fila agrupa series idénticas; para cargas
  diferentes se añade otra fila. Las plantillas no son todavía rutinas guardadas.
- Running: distancia en km, minutos y ritmo medio estimado en min/km.
- Fútbol: tipo de sesión (física, técnica, táctica, partido u otro nombre), duración,
  esfuerzo opcional y observaciones.
- Historial: diez sesiones más recientes del deporte activo, con hora UTC.
  Todos los registros se conservan en Room. No hay todavía borrado ni edición.

## Datos

Room pasa del esquema 1 al 2 mediante una migración explícita que añade una
columna TEXT nullable con los detalles de gimnasio en JSON. Los campos comunes
siguen siendo columnas SQL; la lista de ejercicios se almacena con cada sesión
para guardar todo de forma atómica en una sola inserción. Las sesiones antiguas
sin detalles se leen como listas vacías. No se usa borrado destructivo.

El repositorio mantiene el filtro por cuenta y deporte. Los datos se almacenan
localmente; Room no aporta cifrado automáticamente. Las unidades de los registros
son explícitamente kg y km; la preferencia de Perfil se limita de momento a sus
medidas. No existe sincronización entre dispositivos.

## Validación prevista

Mantener las 54 pruebas anteriores y añadir 8 pruebas de formulario, cálculo,
serialización y ViewModel. Ejecutar los tests Android, build y git diff --check.
Comprobar en el emulador la escritura en Room, el historial tras cerrar/reabrir,
la separación entre dos cuentas y los tres deportes. La migración de una base
existente y las pruebas iOS quedan pendientes de ejecución específica/CI.
