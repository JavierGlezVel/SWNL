# Sistema visual de SWNL

Primer incremento de la fase 2, 22 de noviembre de 2026.
Rama: `features/tema-visual`, desde `develop` (`930bdaa`).

## Decisiones

- Tema oscuro común a Android e iOS, conforme a la definición de producto.
- Fondo #101310, superficies carbón y acento verde eléctrico #B4F34A.
- Texto principal claro #F0F3EA y secundario #BEC8B6.
- Colores semánticos de Material: las pantallas usan primary, onSurface y
  onSurfaceVariant en lugar de definir colores propios.
- Tipografía del sistema, sin descargar fuentes. Estilos centralizados para
  marca, títulos, cuerpo y etiquetas.
- Formas compartidas: radios de 4, 8, 16, 24 y 32 dp según el componente.
- Botón principal con altura mínima de 56 dp; puede crecer al aumentar el texto.
- Bienvenida con contenido limitado a 480 dp de ancho y desplazamiento vertical.
  Las secciones provisionales también permiten desplazamiento.
- Android usa iconos claros en las barras de sistema para acompañar el tema oscuro.

## Organización

`shared/src/core/designsystem/SwnlTheme.kt` concentra colores, tipografía y formas.
`SwnlPrimaryButton.kt` define la acción principal reutilizable.
`App` instala el tema y las pantallas lo consumen a través de `MaterialTheme`.

Este bloque no introduce lógica de negocio, dependencias nuevas ni persistencia.
Las secciones continúan siendo provisionales: no muestran estadísticas inventadas
ni simulan autenticación. El botón de bienvenida conserva el acceso existente.

## Pendientes

- Revisar con el usuario el resultado antes de continuar con el siguiente bloque.
- Iconos vectoriales de inicio, entrenamiento, progreso, nutrición y perfil añadidos
  en este incremento; comparten forma y trazo en Android e iOS.
- Añadir componentes de formularios cuando se concrete el flujo de autenticación.
- Selección de pestaña sincronizada con el historial real de NavController.
  Pulsaciones repetidas no añaden destinos. Atrás vuelve a Inicio y después a la
  bienvenida, donde la barra se oculta. Los estados de las pestañas se conservan
  mediante saveState/restoreState.
- Tema claro, elección de tema y acentos por deporte se abordarán cuando se
  implementen preferencias y personalización.
- Validar iOS en macOS/CI y revisar visualmente tamaños de texto ampliados.

## Validación realizada

- `./kotlin test -p android`: código 0, 3 tests aprobados y ninguno omitido.
  Son los tests existentes de plataforma; no comprueban el aspecto visual.
- Compilación del APK Android e instalación correcta en `emulator-5554`.
- Inspección de capturas de bienvenida e Inicio y comprobación del acceso entre
  ambas: textos, botón, fondo y barra inferior visibles en el tamaño del emulador.
- `git diff --check`: sin errores.
- `./kotlin run -m androidApp` inició la descarga de otra imagen de emulador;
  se canceló y se utilizó el APK generado con el emulador ya conectado mediante ADB.
- iOS y tamaños de texto ampliados pendientes; no se afirma validación completa
  de accesibilidad ni de navegación.
- Publicación mediante PR a develop; integración condicionada a Gitflow, Android
  tests e iOS tests en la revisión actual, según AGENTS.md.
- Regresión Android reproducible con `python3 scripts/check_navigation.py RUTA_ADB
  SERIAL`: cinco pestañas, selección, pulsaciones repetidas y Atrás. Requiere
  el APK instalado y un dispositivo/emulador dedicado; reinicia la app sin borrar datos.


## Segundo incremento: componentes de formularios

Bloque integrado mediante PR #8 (commit `c692cd0`, merge `6eab65b`) tras orden
explícita del usuario. Gitflow, Android tests e iOS tests aprobados en CI
(ejecución 45055863986). La rama de trabajo terminada se ha limpiado.

- `SwnlTextField`: valor controlado por quien lo utiliza, etiqueta permanente,
  placeholder opcional, ayuda, error y estado deshabilitado. El error sustituye
  visualmente a la ayuda. Permite configurar teclado y acciones de IME.
- `SwnlPasswordField`: contraseña oculta inicialmente, control Mostrar/Ocultar
  con etiqueta accesible, teclado de contraseña y autocorrección desactivada.
  No guarda la contraseña ni su visibilidad en almacenamiento persistente.
- `SwnlPrimaryButton`: estado de carga con indicador y texto, deshabilitado durante
  la operación para evitar pulsaciones repetidas. Mantiene el comportamiento
  anterior cuando no está cargando.
- `SwnlSecondaryButton`: acción secundaria con borde, misma altura mínima y forma.
- `SwnlFormPreview`: galería interactiva para el IDE con campos normales, ayuda,
  error, contraseña y controles deshabilitados/cargando. Abrir su función @Preview
  desde el editor; no forma parte de las rutas de la app ni simula un login real.

Los componentes presentan el estado que reciben. La validación del correo, las
reglas de contraseña, las peticiones y los estados del formulario completo se
implementarán con la funcionalidad y su ViewModel; no se duplican aquí.

Validación: `./kotlin test -p android` termina con código 0 y los 3 tests existentes
aprobados. Estos tests no comprueban las interacciones de los formularios. La suite
iOS pasó posteriormente en CI. No se han añadido dependencias.

Comprobaciones adicionales del segundo incremento:

- `./kotlin build -p android`: correcto con la entrada normal de la app.
- Vista previa instalada temporalmente en el emulador y revisada visualmente:
  ayuda, error, campos, botón normal, deshabilitado, carga y secundario.
- Comprobación mediante ADB de una contraseña ficticia: texto visible al mostrar,
  enmascarado al ocultar y etiqueta accesible del control actualizada. El campo
  deshabilitado y el botón en carga exponen estado deshabilitado.
- Se mejoró después el contraste del texto/indicador en carga y se repitieron los
  tests y la compilación. Este ajuste de color no tiene una nueva captura visual.
- App.kt restaurado sin cambios; la galería no se incorpora a la navegación.
- iOS aprobado en CI; comprobación con lectores de pantalla/tamaños ampliados pendiente.
