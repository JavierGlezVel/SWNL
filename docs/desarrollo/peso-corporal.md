# Historial de peso corporal

Progreso permite registrar peso por fecha, corregirlo y eliminarlo tras
confirmación. Hay una medición por día y cuenta, común a todos los deportes.
Guardar otra medición para el mismo día reemplaza su valor; el diálogo lo avisa.
La fecha de un registro existente no se cambia al editarlo.

La gráfica muestra los últimos 90 días del calendario local, con fechas reales,
unidades en kg y valores consultables como texto. No introduce mediciones en días
sin registro. El historial conserva también los datos anteriores al periodo.

Se aceptan coma o punto decimal, pesos de 10 a 500 kg (mismo rango que el perfil)
y fechas desde 1900 hasta hoy. El peso actual del perfil no se convierte en una
medición histórica ni se modifica automáticamente al registrar un peso: no tiene
una fecha de medición conocida. No hay recomendaciones de peso ni objetivos automáticos.

Room pasa de versión 8 a 9 añadiendo `body_weights`; conserva las tablas anteriores.
La clave es cuenta+fecha. No se modifica la autenticación ni se envían mediciones
al servidor. Los errores de carga y guardado permiten reintentar sin perder el
borrador. Las pulsaciones repetidas durante un guardado no lo duplican.

## Validación

- Tests compartidos de valores, decimales, límites, fecha futura, fallo y reintento.
- Test Android de migración desde v8, conservación de una sesión, reinicio,
  actualización en el mismo día, separación de cuentas y borrado.
- Pendiente validar la compilación iOS en CI antes de publicar/integrar.

### Comprobación local

Suite Android: 128 tests superados, incluida la migración desde v8. APK instalada
conservando los datos del emulador. Revisados el panel vacío y el diálogo de
registro; cancelado sin crear mediciones ficticias. CRUD y persistencia cubiertos
por pruebas automatizadas; pendiente una pasada manual completa con mediciones.
