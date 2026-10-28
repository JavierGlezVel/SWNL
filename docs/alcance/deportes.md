# Primer bloque: deportes personalizados

Fecha: 2026-10-28.
Etapa del plan: 1, definición del alcance.
Estado: implementación inicial realizada; validación completa de plataformas pendiente.
Rama: `features/definir-deportes`, actualizada a `18e9fec` de `origin/develop`.

## Objetivo

Permitir que cada persona decida qué deportes quiere llevar en su diario, sin
depender de un catálogo cerrado. Este bloque concreta únicamente la creación y
consulta de deportes. Las sesiones se definirán en otro bloque pequeño.

## Historia de usuario

Como persona que practica deporte, quiero añadir mis propios deportes y verlos
en una lista para organizar posteriormente mis entrenamientos por actividad.

Una historia de usuario explica quién necesita algo y para qué. Los criterios
de aceptación de abajo describen ejemplos observables que permitirán comprobar
si la implementación satisface esa necesidad.

## Propuesta de comportamiento

- La lista comienza vacía y explica cómo añadir el primer deporte.
- El único dato necesario para crear un deporte es su nombre, escrito libremente.
- Se eliminan los espacios al principio y al final y se reducen los espacios
  consecutivos entre palabras a uno. Un nombre vacío no se guarda.
- Se conservan las mayúsculas y los acentos elegidos para mostrar el nombre.
- No se permite repetir un nombre existente ignorando mayúsculas y espacios
  normalizados. Los acentos sí distinguen nombres en esta primera propuesta.
- Si el nombre no es válido, se explica el motivo y se conserva lo escrito para
  poder corregirlo.
- Al guardar correctamente, el deporte aparece una sola vez en la lista.
- La lista mantiene el orden de creación, del más antiguo al más reciente.
- Cancelar la creación no añade ningún deporte.
- Los deportes guardados permanecen disponibles después de cerrar y abrir la app,
  sin conexión y sin iniciar sesión.
- Si guardar falla, se informa del error y se permite reintentarlo; no se anuncia
  un guardado correcto ni se pierde el nombre introducido.

Estas reglas son decisiones propuestas para mantener el primer incremento pequeño;
no implican que el usuario ya haya confirmado cada detalle.

## Criterios de aceptación

| Caso | Acción | Resultado esperado |
| --- | --- | --- |
| Primera apertura | Abrir la lista sin deportes | Ver un estado vacío con una acción para añadir |
| Nombre libre | Crear «Escalada en bloque» | Aparece en la lista sin exigir un deporte de catálogo |
| Normalización | Crear «  Tenis   de mesa  » | Se muestra «Tenis de mesa» |
| Nombre vacío | Intentar guardar solo espacios | Se indica que el nombre es obligatorio; no se crea nada |
| Duplicado | Existiendo «Natación», crear «  NATACIÓN  » | Se informa de que ya existe; la lista no cambia |
| Cancelación | Escribir «Ciclismo» y cancelar | No se añade a la lista |
| Persistencia | Guardar «Natación», cerrar la app y reabrirla | «Natación» sigue disponible |
| Orden | Crear «Natación» y después «Ciclismo» | Aparecen en ese orden |
| Error de guardado | Fallar el almacenamiento al guardar | Ver error y mantener el nombre para reintentar |

Los mismos criterios se aplicarán en Android e iOS. Esta tabla es una especificación,
no un informe de pruebas ejecutadas.

## Límites de este bloque

La implementación incluye una pantalla «Mis deportes» y un diálogo para añadir.
Utiliza preferencias locales de cada plataforma, sin base de datos externa.
No incluye iconos personalizados ni navegación entre pantallas.
Tampoco se implementan sugerencias de deportes, edición, eliminación,
sesiones, rutinas, metas o cuentas.

La edición y la retirada de deportes tendrán su propio alcance. Antes de permitir
eliminarlos habrá que decidir qué ocurre con las sesiones que los referencien.

## Continuación entre chats

- Revisar con el usuario la pantalla y registrar cualquier ajuste.
- Siguiente bloque de la etapa 1: definir los datos mínimos de una sesión y los
  criterios para registrarla y consultarla en el historial.
- Después de cerrar el alcance de la primera versión, pasar a los bocetos de la
  etapa 2; no saltar automáticamente a implementar toda la aplicación.
- Consultar también `PLAN_DESARROLLO.md`. Su integración en `develop` mediante la
  PR #3 ya está incluida en la base de esta rama.

## Validación de este cambio

Se sustituyó la pantalla de ejemplo por el listado, estado vacío y formulario.
Las reglas están en `SportsRepository`, con adaptadores de almacenamiento para
SharedPreferences (Android) y NSUserDefaults (iOS). NSUserDefaults programa el
guardado en disco de forma asíncrona; no ofrece confirmación de escritura duradera
en esta API.

Tras aceptar el usuario la licencia del SDK, `./kotlin test -p android` terminó
correctamente (código 0): 8 tests aprobados, incluidos 5 de SportsRepository,
sin fallos ni tests omitidos. El bloqueo anterior por la licencia está resuelto.
No se ha realizado comprobación visual en dispositivo ni comprobación de
persistencia tras reinicio real. iOS queda pendiente de macOS/CI.
Antes de publicar o integrar deben cumplirse los controles de `AGENTS.md`.
