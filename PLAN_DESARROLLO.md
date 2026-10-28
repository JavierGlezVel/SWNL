# Plan de desarrollo de SWNL

Actualizado: 2026-10-28.

## Objetivo acordado

Diario deportivo para Android e iOS que permita al usuario gestionar los deportes
que practica, registrar entrenamientos y consultar su evolución. No se limita a
un deporte concreto. Más adelante incluirá ejercicios, rutinas y metas.

Primera versión útil: elegir un deporte, registrar un entrenamiento y volver a
consultarlo.

## Forma de trabajo

- Un chat por etapa o funcionalidad pequeña, dentro del proyecto SWNL.
- Leer AGENTS.md y este documento al iniciar cada chat.
- Explicar las decisiones y los conceptos antes de implementar cada bloque.
- Trabajar por incrementos pequeños y repasar qué cambió, por qué y cómo se probó.
- No avanzar a otra etapa sin que el usuario indique que quiere continuar.
- Al terminar cada etapa, actualizar aquí decisiones, resultados, pruebas,
  pendientes y próximo paso. No marcar como terminado lo que no se ha comprobado.
- Seguir el Gitflow y las validaciones de AGENTS.md.

## Etapas

| Etapa | Resultado esperado | Estado |
| --- | --- | --- |
| 1. Alcance | Historias de usuario y criterios de aceptación de la primera versión | En definición |
| 2. Pantallas | Bocetos y navegación del flujo deporte → sesión → historial | Pendiente |
| 3. Datos | Modelo inicial y decisión sobre medidas y unidades | Pendiente |
| 4. Base técnica | Revisión del proyecto, arquitectura sencilla y validación inicial | Pendiente |
| 5. Deportes | Crear, listar y editar deportes con persistencia local | Pendiente |
| 6. Diario | Registrar, consultar, editar y eliminar sesiones | Pendiente |
| 7. Ejercicios y rutinas | Planificaciones reutilizables separadas de las sesiones realizadas | Pendiente |
| 8. Metas | Objetivos medibles y seguimiento del progreso | Pendiente |
| 9. Estabilización | Accesibilidad, errores y validación de Android e iOS | Pendiente |

Las etapas grandes pueden dividirse en varios chats. Este orden puede ajustarse
según las prioridades del usuario.

## Etapa 1: propuesta inicial de alcance

Esta sección es una propuesta de detalle; el objetivo general ya está acordado.

1. Como usuario, puedo crear un deporte con un nombre elegido por mí y seleccionarlo
   al registrar una sesión.
2. Puedo registrar una sesión con deporte, fecha, duración opcional y notas
   opcionales. Las medidas adicionales se decidirán antes de implementar el modelo.
3. Puedo ver mis sesiones ordenadas por fecha y abrir sus detalles.
4. Mis deportes y sesiones se conservan al cerrar y volver a abrir la app.
5. Puedo corregir y eliminar sesiones. La eliminación de deportes con historial
   requiere una decisión previa para evitar perder registros involuntariamente.

Se propone comenzar con almacenamiento local y sin cuenta. Cuentas,
sincronización, notificaciones, funciones sociales, GPS y cronómetro en directo
quedan fuera de este primer alcance propuesto. Registrar duración manualmente
no implica implementar un cronómetro.

Ejemplo de aceptación del recorrido principal: crear «Natación», registrar una
sesión con fecha, 30 minutos y una nota, cerrar la app y encontrarla al reabrirla.
El mismo recorrido debe servir para un deporte personalizado.

## Decisiones pendientes

- Confirmar los campos mínimos de una sesión y las medidas de la primera versión.
- Decidir si el usuario creará todos los deportes o también tendrá sugerencias.
- Definir qué ocurre al retirar un deporte que ya tiene sesiones.
- Elegir almacenamiento y estructura técnica tras revisar el proyecto existente.

## Punto de continuación

- Plan general integrado en `origin/develop` mediante la PR #3.
- Primer bloque de alcance documentado en [deportes personalizados](docs/alcance/deportes.md),
  en la rama `features/definir-deportes`, basada en `18e9fec` de `origin/develop`.
- Por petición del usuario se adelantó la implementación del primer bloque:
  pantalla «Mis deportes», creación, listado, validaciones y almacenamiento local.
  No se han implementado sesiones, edición ni eliminación.
- Próximo paso: revisar la pantalla en dispositivo y completar la validación iOS.
  Después concretar los datos mínimos de las sesiones.
- Los cambios de este bloque están locales, sin commit ni publicación. Un worktree
  nuevo no hereda estos cambios sin commit.
- Tras aceptar el usuario la licencia SDK, `./kotlin test -p android` terminó
  correctamente (código 0): 8 tests ejecutados y aprobados, ninguno omitido.
  iOS y la revisión en dispositivo siguen pendientes. Antes de cualquier push o
  merge se aplican los controles de AGENTS.md.

## Mensaje para iniciar el siguiente chat

> Lee AGENTS.md y PLAN_DESARROLLO.md. Vamos a trabajar únicamente en la etapa 1:
> revisar y validar el bloque implementado de deportes personalizados. Explícame las
> decisiones paso a paso; todavía no implementes las siguientes funcionalidades. Al terminar,
> actualiza el plan con lo acordado y el punto de continuación.
