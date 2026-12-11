# Valoraciones física y técnica de fútbol

En Entrenar, una sesión finalizada de fútbol permite registrar o editar dos
valoraciones opcionales e independientes:

- Física: energía, resistencia y respuesta física durante la sesión.
- Técnica: control, pase, conducción o golpeo, según lo trabajado.

La escala va de 1 (muy baja) a 5 (muy buena). Son percepciones personales, no
medidas objetivas. Se mantienen separadas del esfuerzo (1–10) y del rendimiento
percibido general (1–5). Cada valoración se puede quitar sin modificar las otras.
El borrador se aplica al pulsar Guardar resultados; Cancelar no cambia la sesión.

También se pueden incluir al registrar una sesión ya realizada. No se admiten
valoraciones en sesiones activas, programadas ni de otros deportes: la restricción
está tanto en el flujo de edición como en el modelo de dominio.

Progreso muestra dos gráficas de medias diarias, sujetas al filtro de 7/30/90 días.
Cada promedio excluye sus propios valores ausentes; no usa ceros ni copia la
valoración general. Fechas, valores y unidades se pueden consultar en Ver datos.
El historial y el detalle muestran las valoraciones guardadas.

## Persistencia

Room pasa de versión 9 a 10, añadiendo dos columnas opcionales. Las sesiones
antiguas conservan todos sus datos y quedan sin estas valoraciones. No se cambian
cuentas ni resultados de otros deportes. Se mantiene la separación por usuario.

## Validación

- Modelo: escala, deporte y estado; resultados opcionales independientes.
- Agregación: promedio diario y omisión de valores ausentes.
- ViewModel: registro, edición, fallo/reintento, doble pulsación, quitar una
  valoración, cancelación y bloqueo de sesiones activas.
- Room Android: migración desde v9, conservación de datos anteriores, reinicio,
  edición a null y aislamiento por cuenta.
- iOS debe superar CI antes de publicar e integrar este incremento.

Recorrido manual para la validación final: finalizar una sesión de fútbol,
registrar física 3 y técnica 5, guardar, reiniciar y comprobar detalle/historial/
gráficas; quitar física, guardar y comprobar que técnica permanece. Cancelar otro
cambio y verificar que no altera los valores. Usar una cuenta de prueba propia.

### Resultado local

- `./kotlin test -p android`: 133 tests superados.
- `./kotlin build -p android`: correcto; APK instalada conservando datos.
- Revisión visual en el emulador del formulario de una sesión finalizada:
  ambos selectores, escalas, esfuerzo, guardar y cancelar visibles y separados.
  Cancelado sin modificar las valoraciones de la sesión existente.
- Pendiente recorrido manual completo de guardado y gráficas en la validación final;
  persistencia, edición y agregación ya comprobadas por tests.
