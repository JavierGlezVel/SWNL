# Rutinas personalizadas de gimnasio

La biblioteca «Mis rutinas» permite crear, editar, borrar y reutilizar planes de
 ejercicios por cuenta. Las plantillas Empuje/Tirón/Pierna pueden servir como base.
Cada ejercicio guarda nombre, series, repeticiones y peso previsto (kg).

Una rutina no es una sesión realizada. Se puede cargar en el asistente de registro
 de una sesión terminada o en «Registrar o editar resultados» de una sesión
 finalizada. El usuario ajusta los valores para reflejar lo realmente realizado.
 Guardar o borrar una rutina no cambia el historial ni sus estadísticas.
 No se vincula una rutina a una sesión programada o activa: los resultados se
 introducen únicamente al terminar, respetando la arquitectura de la PR #16.

## Persistencia

Room pasa de 4 a 5 con una migración aditiva: tabla `gym_routines` con clave
 primaria compuesta `(userId, id)` y ejercicios JSON. No se modifican las tablas
 de sesiones ni los marcadores de importación. Se reutiliza el codec de ejercicios.
 No se utiliza una migración destructiva. Las rutinas son locales al dispositivo.

## Validación pendiente

- `kotlin.bat test -p android`: se esperan 98 pruebas si se mantienen las 92 anteriores.
- `kotlin.bat build -p android` y `git diff --check`.
- Revisar y versionar el esquema Room 5 generado, conservando los anteriores.
- Probar migración, CRUD, aislamiento, reutilización y estadísticas en Android.
- Validar Android, iOS y Gitflow en CI antes de integrar la PR.
