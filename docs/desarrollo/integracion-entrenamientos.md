# Integración de los dos desarrollos de entrenamientos

Preparada y validada localmente el 30 de noviembre de 2026.

## Origen y alcance

- Javier: `072c88b`, con los commits anteriores de persistencia, diario, dashboard,
  rendimiento, agenda, estados y gráfica.
- Alberto: `2c5f28c`, integrado en `origin/develop` mediante `255f90c` (PR #15).
- Se prepara un merge local de `origin/develop` en
  `features/persistencia-entrenamientos` con `--no-ff --no-commit`.
  Tras la revisión, el usuario autoriza el commit y la PR hacia `develop`.

| Área | Resultado combinado |
| --- | --- |
| Entrenar | Menú y asistente de Javier; activas, programadas e historial; calendario y hora local |
| Ciclo | Empezar / finalizar, duración real y valoración solo después de finalizar |
| Gimnasio | Plantillas Empuje/Tirón/Pierna, ejercicios, series, repeticiones y kg de Alberto |
| Running | Distancia en km y ritmo calculado con duración real |
| Fútbol | Accesos a Física/Técnica/Táctica/Partido y nombre libre |
| Valoraciones | Esfuerzo 1–10 separado de rendimiento percibido 1–5 |
| Inicio | Botón destacado, última sesión, totales, últimos 7 días y gráfica |
| Progreso | Historial completo, acumulados, 7 días, cargas máximas y marcas de running |
| Datos ausentes | No inventar distancia, carga ni valoraciones; solo sesiones completadas en las métricas |

Los resultados se añaden al registrar una sesión ya terminada o desde
«Registrar o editar resultados» en el detalle de una sesión finalizada. Se pueden
corregir sin crear otra sesión. Las plantillas no equivalen todavía a rutinas
personalizadas guardadas. Las unidades de resultados siguen siendo kg/km; la
preferencia de Perfil sigue limitada a las medidas personales.

## Decisión sobre almacenamiento

Ambas implementaciones definieron versiones 1 y 2 distintas bajo el mismo nombre
de clase Room, pero utilizan archivos distintos:

- Javier: `training.db` (Android filesDir; iOS Application Support), versiones 1–3.
- Alberto: `swnl_training.db` (Android noBackupFilesDir; iOS Application Support),
  versiones 1–2.

La base unificada mantiene `training.db` y pasa a versión 4, añadiendo distancia,
esfuerzo, ejercicios JSON y marcadores de importación. Se conservan las migraciones
1→2→3→4 y los esquemas originales de Javier. Los dos esquemas de Alberto se
conservan como referencia independiente en `esquemas-alberto/`.

Al acceder con una cuenta, si existe `swnl_training.db`, se abre en modo solo
lectura y se importan únicamente sus filas. Los IDs numéricos se transforman en
UUID deterministas de un espacio reservado; no se reescriben IDs existentes.
Importación y marcador por cuenta se guardan juntos en una transacción. Reabrir
no duplica registros, y borrar uno importado no lo vuelve a importar. Se conserva
el archivo fuente. Si falla la lectura o hay datos inválidos, no se marca la cuenta
como importada ni se oculta el error; se puede reintentar tras resolverlo.

Se conservan timestamps, títulos, observaciones, esfuerzo y detalles de ejercicios
originales, sin convertir esfuerzo en rendimiento ni adivinar datos ausentes.
Los registros de Alberto eran sesiones realizadas y se importan como completadas.
La importación es de una sola vez por cuenta: no sirve de sincronización con una
instalación antigua que siga escribiendo después de importar.

## Comprobaciones y revisión

Validación local de la combinación:

- `./kotlin test -p android`: 92 pruebas superadas.
- `./kotlin build -p android`: compilación correcta; APK instalado en el emulador.
- `git diff --cached --check`: sin errores; sin archivos con conflictos pendientes.
- Revisión visual de Inicio y Progreso con los datos existentes del emulador.

Los tests de Alberto se han adaptado al repositorio reactivo compartido:
formularios y resúmenes se mantienen, los escenarios de repositorio se ejecutan
contra SQLite real en `SportsRepositoryTest`, y los de ViewModel conservan la
comprobación de errores, limpieza y prevención de duplicados. Se añaden pruebas
de importación, mezcla de estados y separación de ambas valoraciones.

Para revisar manualmente:

1. Inicio: sesión y gráfica anteriores conservadas; botón destacado y resumen semanal.
2. Entrenar: agenda y categorías anteriores; calendario y finalización.
3. Detalle finalizado: registrar resultados, guardarlos y comprobar Progreso.
4. Gimnasio: cargar una plantilla, completar pesos/series/repeticiones y guardar.
5. Running: registrar distancia y comprobar ritmo ponderado y mejor marca.

La publicación e integración se realizan mediante PR y merge commit. Las
comprobaciones de CI de la PR #15 solo validan la versión de Alberto, no esta
combinación. La nueva PR debe superar Gitflow, Android e iOS antes de integrarse.
No se ha ejecutado iOS desde Linux.
