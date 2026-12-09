# Nutrición y edición de perfil

## Alcance
- Diario manual por fecha local, con desayuno, almuerzo, merienda y cena.
- Calorías introducidas independientemente de los macronutrientes; los totales suman los valores registrados, no estiman recetas ni recomiendan dietas.
- Agua en incrementos de 250/500 ml; eliminación confirmada de registros.
- Objetivos opcionales configurables por cuenta. Cero significa sin objetivo. Los objetivos vigentes se muestran también al consultar días anteriores (no existe histórico de objetivos).
- Edición de datos personales, objetivo y deporte. Reutiliza ProfileSession y LocalProfileRepository, con validación y confirmación de guardado antes de publicar los cambios en navegación.
- Altura/peso se editan en cm/kg; la preferencia de visualización DataStore permanece intacta. El deporte seleccionado filtra las sesiones y rutinas; cambiarlo no elimina el historial.
- Acceso a Nutrición desde Inicio, tarjetas con contraste, barras de resumen y etiquetas de navegación más compactas. Mantiene colores, iconos y arquitectura actuales.

## Almacenamiento
Room 6 añade nutrition_entries y nutrition_targets a training.db mediante Migration(5, 6), sin modificar tablas existentes. Todas las operaciones filtran userId. Datos locales por dispositivo; no hay sincronización de nutrición en Supabase ni cifrado adicional de Room. El perfil mantiene su almacenamiento seguro actual. El correo y la contraseña siguen gestionándose mediante autenticación.

## Validación
- `kotlin.bat test -p android`, `kotlin.bat build -p android` y `git diff --check`.
- Suite de 8 pruebas comunes y 1 Android de nutrición/perfil, incluyendo SQLite real y migración. Deben ejecutarse también los tests existentes. iOS se valida en CI.
- En Android, actualizar sobre una instalación v5 sin borrar datos: revisar entrenamientos, importaciones y rutinas antiguas. Guardar comidas y agua, cambiar de fecha, editar/eliminar, reiniciar, cambiar de cuenta y comprobar aislamiento.
- Editar perfil, cambiar deporte y volver al anterior, comprobar datos anteriores y persistencia de unidades. Probar datos no válidos y cancelar formularios.
- No hacer commit hasta revisar los cambios y el resultado local. No mergear hasta superar Gitflow, Android e iOS.
