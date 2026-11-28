# Inicio adaptable al deporte

Primer bloque de la fase 5, en `features/dashboard-deportivo`.

## Qué incluye

Inicio utiliza el perfil local de la cuenta autenticada: nombre, objetivo y
deporte. El contenido y el color cambian según el deporte seleccionado.

| Deporte | Acento | Métricas previstas |
| --- | --- | --- |
| Gimnasio | Verde | Sesiones, volumen de carga, marcas personales |
| Running | Azul | Distancia, tiempo total, ritmo medio |
| Fútbol | Naranja | Sesiones, minutos entrenados, rendimiento percibido |

Todas muestran «Sin datos disponibles». Todavía no existe un registro de
entrenamientos que permita calcularlas: mostrar cero daría a entender que se ha
consultado una fuente de datos real. Las tarjetas explican que el registro llegará
en un bloque posterior.

«Ver sección Entrenar» abre la sección existente, que sigue siendo provisional.
«Ver mi perfil deportivo» abre el perfil actual. Ambos accesos usan las mismas
reglas de navegación que la barra inferior.

## Organización del código

- `shared/src/feature/dashboard/DashboardContent.kt`: contenido derivado del
  perfil; no guarda una copia entre cuentas ni calcula estadísticas ficticias.
- `shared/src/feature/dashboard/DashboardScreen.kt`: pantalla desplazable,
  tarjetas sin altura fija y ancho máximo para pantallas grandes.
- `shared/src/feature/dashboard/DashboardPreviews.kt`: vistas previas de los tres
  deportes con datos de ejemplo exclusivos de las previews.
- `shared/src/app/AppNavigation.kt`: integración con Inicio, Entrenar y Perfil.
- `shared/test/dashboard/DashboardContentTest.kt`: métricas por deporte,
  sustitución del perfil y conservación del objetivo elegido.

Se reutilizan `core/design` y los componentes existentes. No se añade otra capa
de almacenamiento ni un ViewModel: este bloque solo presenta el perfil recibido.

## Validación de este bloque

Comprobado en Linux el 28 de noviembre de 2026:

- `./kotlin test -p android`: 43 tests satisfactorios, sin fallos.
- `./kotlin build -p android`: compilación satisfactoria.

Comprobado también en el emulador Android con una sesión iniciada y perfil de
fútbol:

- Inicio muestra el nombre, objetivo y contenido del deporte del perfil.
- Los cinco iconos vectoriales originales se muestran en la barra inferior.
- El acceso a Entrenar abre su sección y Atrás devuelve a Inicio.
- El desplazamiento permite consultar las tres métricas y el acceso al perfil.
- El botón del perfil abre su pantalla; la barra inferior devuelve a Inicio
  conservando la posición de desplazamiento.

Pendiente de comprobación manual:

1. Revisar visualmente perfiles de gimnasio y running (su contenido está cubierto
   por tests y dispone de previews).
2. Reiniciar y cambiar de cuenta; comprobar que se presenta el perfil correcto.
3. Revisar nombres largos, texto ampliado y lector de pantalla.

Los tests y la comprobación visual de iOS quedan pendientes del entorno macOS/CI.

## Siguiente bloque

Preparar la persistencia de actividad (fase 6) y después ejercicios/rutinas de
gimnasio (fase 7). Las estadísticas reales, evolución y resúmenes se conectarán
cuando existan registros y reglas de cálculo. Este bloque no completa esas partes
de la fase 5 ni implementa edición del perfil.
