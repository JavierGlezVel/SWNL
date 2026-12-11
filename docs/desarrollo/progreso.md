# Historial, progreso e Inicio con datos reales

> Este documento describe el bloque original de Alberto. Para el estado combinado
> con agenda, edición, hora local e importación, consulta [integración](integracion-entrenamientos.md).

Las secciones Inicio y Progreso consultan las sesiones de Room de la cuenta
activa y de su deporte principal. No se añaden datos de ejemplo.

- Inicio muestra el último entrenamiento y el resumen de los últimos siete días.
- Progreso incluye el resumen de siete días, los acumulados y el historial
  ordenado de más reciente a más antiguo. Por defecto muestra las últimas cinco
  sesiones; «Ver todo el historial» despliega el resto en la misma pantalla y
  permite volver a las últimas cinco. El filtro de las gráficas no limita el historial.
- Gimnasio: volumen (series × repeticiones × peso), mayor carga registrada por
  ejercicio y duración. Las sesiones antiguas sin detalles no inventan volumen.
- Running: distancia, duración, ritmo medio ponderado por distancia, mejor
  ritmo medio de una sesión y mayor distancia registrada.
- Fútbol: sesiones, minutos y media del esfuerzo declarado (solo valoraciones
  presentes); no se presenta el esfuerzo como una medida objetiva de rendimiento.

Los últimos siete días son una ventana móvil de 168 horas, no una semana de
calendario. El ritmo medio se obtiene del tiempo total dividido por la distancia
acumulada. Las marcas de gimnasio son cargas registradas, no estimaciones de 1RM.
Las fechas se presentan en UTC; las unidades deportivas siguen en kg y km.

El repositorio emite una señal de actualización después de insertar una sesión;
los ViewModels vuelven a leer Room. Los errores de lectura se muestran como tales,
no como un historial vacío. La consulta sigue filtrada por UUID y deporte.
No cambia el esquema de la base de datos ni se borran registros.

## Validación prevista

- Tests de resúmenes vacíos, ventana temporal, ritmo, volumen, marcas, esfuerzo,
  ordenación, recarga y reintento tras error.
- Verificar Inicio y Progreso en las tres cuentas del emulador, añadir una sesión,
  volver a Inicio, cerrar la app y comprobar persistencia.
- Compilar y ejecutar tests de Android; validar iOS en CI antes de integrar.

Las rutinas personalizadas ya están integradas. Las [gráficas de tendencia](graficas-progreso.md)
se han implementado en el bloque actual, pendiente de revisión y publicación.
No hay sincronización entre dispositivos.
