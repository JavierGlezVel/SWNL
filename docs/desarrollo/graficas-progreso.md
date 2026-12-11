# Gráficas de evolución

La sección Progreso incorpora Evolución, separada de las tarjetas de acumulados.
Los filtros 7, 30 y 90 días solo afectan a las gráficas, incluyen hoy y utilizan
fechas del calendario local, incluso cuando hay cambio de horario.

El selector de métrica muestra una única gráfica deportiva cada vez, con las
opciones del deporte activo. Se recuerda la selección y el periodo por cuenta y
deporte durante la navegación. En gimnasio, el selector de ejercicio aparece
solo al consultar peso por ejercicio. La gráfica de peso corporal permanece
plegada hasta pulsar «Ver evolución del peso» en su propio apartado.

| Deporte | Gráficas |
| --- | --- |
| Gimnasio | Mayor peso por serie del ejercicio seleccionado y volumen diario total. |
| Running | Ritmo medio diario ponderado por distancia y distancia semanal. |
| Fútbol | Sesiones diarias, minutos, esfuerzo y valoraciones física/técnica medias diarias. |
| Todos | Rendimiento percibido medio diario, sobre 5. |

Solo entran sesiones finalizadas del deporte y cuenta activos. Las fechas futuras
se excluyen. Las sesiones sin resultados o valoraciones no inventan mediciones;
la cuenta de sesiones sí incluye ceros en días sin actividad. El volumen utiliza
las series realmente registradas, incluidas las confirmadas durante una rutina.
Los nombres de ejercicio se comparan ignorando espacios exteriores y mayúsculas.

Las semanas empiezan el lunes. La primera y última pueden ser parciales según el
filtro; los días fuera del periodo no contribuyen. El ritmo usa tiempo dividido
por distancia, nunca la media simple de los ritmos individuales.

Cada gráfica muestra unidad, escala, fechas y último dato. El eje horizontal
respeta los días transcurridos. Un dato aislado aparece como un punto; datos
idénticos o cero no causan división por cero. «Ver datos» muestra las fechas y
valores como texto accesible, sin depender de interpretar el color o el dibujo.
Las líneas unen observaciones; no son mediciones de los días intermedios.

## Validación

`ProgressTrendsTest` cubre límites locales con cambio de horario, exclusión de
sesiones activas, otros deportes y fechas futuras, ponderación del ritmo,
semanas parciales, nombres de ejercicio, volumen y valoraciones ausentes.

Ejecutar `./kotlin test -p android` y `./kotlin build -p android`. Validar iOS en CI
antes de integrar. Recorrido manual: abrir Progreso en cada deporte, cambiar los
tres periodos, elegir ejercicio en gimnasio y desplegar «Ver datos». Editar una
sesión finalizada y comprobar que la gráfica se actualiza sin duplicarla.

Los bloques posteriores añaden [peso corporal](peso-corporal.md) y
[valoraciones de fútbol](valoraciones-futbol.md), con sus migraciones de Room.
No se añaden datos de demostración a la cuenta. Las gráficas usan kg, km y min/km,
como los resultados deportivos actuales.

### Resultado local del bloque

- `./kotlin test -p android`: 125 tests superados.
- `python3 -m unittest discover -s scripts/tests -v`: 8 tests superados.
- `./kotlin build -p android`: compilación correcta; APK instalado conservando datos.
- Revisada en el emulador la pantalla Running sin sesiones y selección de 90 días.
- Revisado también un punto de rendimiento percibido de fútbol con datos existentes.
  Pendiente revisión visual con series múltiples en los tres deportes y validación iOS.

### Selector de gráficas

133 tests Android superados y compilación correcta tras añadir el selector.
Comprobado en emulador: selección de valoración técnica en fútbol, conservación
del periodo de 90 días y visualización de una sola gráfica deportiva.
