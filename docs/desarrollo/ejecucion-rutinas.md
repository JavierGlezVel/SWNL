# Ejecución de rutinas de gimnasio

Bloque de trabajo del 10 de diciembre de 2026: `features/ejecucion-rutinas`.

## Recorrido

1. Perfil con deporte Gimnasio → Entrenar → Mis rutinas.
2. Crear una rutina o elegir una existente y pulsar «Empezar rutina».
3. Ajustar repeticiones y kg de cada serie; «Completar serie» confirma y guarda
   esos valores. Los campos todavía sin confirmar no son resultados guardados.
4. Salir o cerrar la app; volver a Entrenar → Activas y abrir la sesión.
5. «Desmarcar para corregir» permite volver a introducir una serie antes del cierre.
6. Finalizar, confirmar y valorar el rendimiento. Las series pendientes se omiten.
7. Inicio y Progreso contabilizan únicamente los resultados de sesiones finalizadas.

El tiempo transcurrido incluye el tiempo que la app permanece cerrada. No hay
pausa ni cronómetro de descansos en este bloque. Se conserva el registro manual
de sesiones terminadas y la carga de rutinas como plantilla de resultados.

## Datos

Room 7 añade `executionJson` nullable a las sesiones con migración 6→7. La copia
incluye nombre de rutina, ejercicios y series con repeticiones, kg y confirmación.
No se depende de la rutina original: editarla o eliminarla no cambia la sesión.
El guardado de una serie es un único upsert, aislado por cuenta como las sesiones
existentes. Los fallos de guardado no adelantan el estado confirmado de la UI.

Las estadísticas usan las series confirmadas, sin sumar las cargas previstas ni
contar dos veces los ejercicios del formato antiguo. Los resultados detallados
de una rutina finalizada son de solo lectura; se pueden añadir esfuerzo y
valoración. No se altera el histórico manual anterior, las rutinas ni nutrición.

## Validación

Pruebas del modelo y ViewModel: progreso, pesos diferentes, exclusión de series
pendientes, errores de escritura, recuperación, finalización y valoración.
Prueba Android con SQLite real: migración desde esquema 6, reapertura y aislamiento
entre cuentas. Ejecutar junto a toda la suite mediante `./kotlin test -p android`.
Validar iOS en CI antes de publicar la integración.

Resultado local: `./kotlin test -p android`, 110 pruebas superadas (incluye las
107 anteriores). `git diff --check` correcto. iOS y revisión visual en emulador
pendientes; no había un dispositivo Android conectado durante este bloque.
`./kotlin build -p android`: compilación correcta y APK generado.

## Revisión visual solicitada

Los botones reutilizan `core/design/SwnlButtons.kt` (forma media, área táctil
mínima de 48 dp y jerarquía relleno/contorno/texto). Las pantallas autenticadas
heredan un acento por destino: gimnasio verde, running azul, fútbol naranja y
nutrición verde; los diálogos heredan ese mismo tema. El rojo se reserva a errores
y acciones destructivas. Se conservan los componentes de formularios existentes.

Nutrición permite abrir un calendario mensual desde «Elegir fecha», navegar por
meses/años y seleccionar días pasados u hoy. Mantiene los accesos rápidos entre
días. La conversión de DatePicker usa medianoche UTC para evitar desplazar el día
por zona horaria; las fechas futuras están deshabilitadas.

«Mis rutinas» aparece únicamente cuando el deporte del perfil es Gimnasio.

Revisión adicional: 112 pruebas Android superadas con el calendario. APK instalado
sin borrar datos; verificados Inicio en Running y apertura del calendario en
Nutrición. Los botones de contorno/texto fijan explícitamente el acento para no
heredar el gris de las tarjetas. El calendario usa el idioma del sistema para
meses y días; los botones de la aplicación están en español.
