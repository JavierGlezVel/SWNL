# Plan de desarrollo de SWNL

Actualizado: noviembre de 2026.

## 1. Nombre del proyecto

**SWNL — Sport With No Limits**

Aplicación multiplataforma de planificación, registro y seguimiento deportivo
desarrollada con Kotlin Multiplatform y Compose Multiplatform.

El objetivo es ofrecer una experiencia común para cualquier usuario, pero adaptar
las herramientas, métricas y pantallas principales al deporte practicado.

---

## 2. Objetivo general

SWNL permitirá al usuario:

- crear una cuenta e iniciar sesión;
- configurar su perfil deportivo;
- definir sus objetivos;
- elegir su deporte principal;
- planificar entrenamientos;
- registrar entrenamientos realizados;
- consultar su evolución;
- controlar información básica de nutrición;
- visualizar estadísticas relacionadas con su deporte.

La aplicación tendrá un núcleo común, pero cada deporte podrá presentar
funcionalidades y métricas específicas.

---

## 3. Deportes iniciales

La primera versión completa de SWNL estará centrada en tres deportes:

### Gimnasio

Permitirá:

- crear rutinas;
- consultar ejercicios;
- organizar ejercicios dentro de una rutina;
- registrar series;
- registrar repeticiones;
- registrar peso utilizado;
- guardar entrenamientos;
- consultar marcas personales;
- analizar la evolución.

### Running

Permitirá:

- registrar sesiones de carrera;
- guardar distancia;
- guardar duración;
- calcular ritmo medio;
- consultar sesiones anteriores;
- registrar marcas;
- seguir objetivos de distancia o tiempo.

No se considera obligatorio implementar GPS en tiempo real para la primera versión.

### Fútbol

Permitirá:

- registrar entrenamientos;
- indicar duración;
- clasificar el tipo de sesión;
- registrar trabajo físico;
- registrar trabajo técnico;
- anotar sensaciones;
- consultar evolución y número de sesiones.

---

## 4. Deportes futuros

La arquitectura deberá permitir incorporar nuevos deportes posteriormente sin
modificar el núcleo completo de la aplicación.

Ejemplos:

- ciclismo;
- natación;
- baloncesto;
- tenis;
- pádel;
- senderismo;
- deportes personalizados.

Estos deportes quedan fuera del MVP.

---

## 5. Experiencia inicial

Al abrir SWNL por primera vez el usuario seguirá este recorrido:

1. Pantalla de bienvenida.
2. Inicio de sesión o creación de cuenta.
3. Introducción de datos personales.
4. Selección de objetivo deportivo.
5. Selección de deporte principal.
6. Acceso al dashboard personalizado.

Datos iniciales previstos:

- nombre;
- edad;
- altura;
- peso;
- objetivo;
- deporte principal.

Los datos sensibles o relacionados con salud se limitarán a la información
necesaria para las funciones de la aplicación.

---

## 6. Objetivos disponibles

Inicialmente se contemplan:

- ganar masa muscular;
- perder grasa;
- mejorar resistencia;
- mejorar rendimiento deportivo;
- mantenerse en forma.

Cada deporte podrá utilizar estos objetivos de forma distinta.

---

## 7. Navegación principal

Una vez completado el onboarding, la aplicación tendrá cinco áreas principales:

- Inicio;
- Entrenamiento;
- Progreso;
- Nutrición;
- Perfil.

El contenido de algunas áreas cambiará dependiendo del deporte seleccionado.

---

## 8. Dashboard personalizado

### Gimnasio

Podrá mostrar:

- rutina prevista;
- último entrenamiento;
- sesiones semanales;
- volumen de entrenamiento;
- marcas personales.

### Running

Podrá mostrar:

- kilómetros semanales;
- número de sesiones;
- tiempo total;
- ritmo medio;
- progreso hacia un objetivo.

### Fútbol

Podrá mostrar:

- entrenamiento previsto;
- sesiones realizadas;
- minutos entrenados;
- trabajo físico;
- trabajo técnico;
- rendimiento percibido.

---

## 9. Nutrición

La primera versión incluirá seguimiento nutricional básico.

Podrá permitir:

- registrar comidas;
- registrar calorías;
- registrar proteínas;
- registrar carbohidratos;
- registrar grasas;
- registrar consumo de agua.

SWNL no se plantea como una aplicación médica ni realizará diagnósticos o
prescripciones nutricionales.

Funciones avanzadas como generación automática de dietas podrán estudiarse
como ampliaciones futuras.

---

## 10. Progreso

La sección de progreso mostrará información adaptada al deporte.

Ejemplos:

### Gimnasio

- evolución de peso levantado;
- volumen de entrenamiento;
- marcas personales.

### Running

- evolución del ritmo;
- mejores tiempos;
- distancia semanal.

### Fútbol

- sesiones realizadas;
- minutos entrenados;
- evolución de valoraciones físicas y técnicas.

También podrán registrarse medidas generales como peso corporal.

---

## 11. Arquitectura

SWNL utilizará:

**MVVM + Repository + arquitectura por capas.**

Capas principales:

### Presentation

Contendrá:

- pantallas Compose;
- componentes visuales;
- ViewModels;
- estados de interfaz;
- navegación.

### Domain

Contendrá:

- modelos;
- reglas de negocio;
- lógica independiente de la interfaz.

### Data

Contendrá:

- repositorios;
- almacenamiento local;
- servicios remotos;
- autenticación.

El objetivo es mantener separada la interfaz de usuario de la lógica y de las
fuentes de datos.

---

## 12. Tecnología

Tecnologías previstas:

- Kotlin Multiplatform;
- Compose Multiplatform;
- ViewModel;
- StateFlow;
- Navigation Compose Multiplatform;
- Room;
- DataStore;
- sistema de autenticación multiplataforma.

La tecnología concreta de autenticación se decidirá antes de implementar dicha fase.

---

## 13. Persistencia

Se utilizarán diferentes mecanismos según el tipo de información.

### Room

Para datos estructurados:

- rutinas;
- ejercicios;
- entrenamientos;
- series;
- sesiones deportivas;
- progresos;
- registros nutricionales.

### DataStore

Para preferencias:

- onboarding completado;
- unidades;
- configuración visual;
- deporte seleccionado;
- opciones de usuario.

---

## 14. Trabajo colaborativo

Se utilizará Gitflow.

Ramas principales:

- `master`: versiones estables;
- `develop`: integración del desarrollo;
- `features/<nombre>`: nuevas funcionalidades;
- `release/<version>`: preparación de versiones;
- `hotfix/<nombre>`: correcciones urgentes.

Cada funcionalidad deberá desarrollarse en una rama independiente.

Ejemplos:

- `features/auth`;
- `features/onboarding`;
- `features/gym-routines`;
- `features/progress`;
- `features/running`;
- `features/football`.

Las funcionalidades se integrarán mediante Pull Request.

---

## 15. MVP

Para considerar que SWNL dispone de una primera versión funcional deberá existir
como mínimo:

1. navegación de la aplicación;
2. registro e inicio de sesión;
3. onboarding;
4. perfil de usuario;
5. selección de deporte;
6. dashboard personalizado;
7. módulo de gimnasio funcional;
8. registro de entrenamientos;
9. historial;
10. progreso;
11. soporte básico para running;
12. soporte básico para fútbol;
13. sección básica de nutrición.

---

## 16. Fuera del alcance inicial

No son requisitos obligatorios del MVP:

- GPS en directo;
- mapas;
- integración con smartwatch;
- Google Health Connect;
- Apple Health;
- redes sociales;
- chat;
- inteligencia artificial;
- entrenador virtual;
- generación médica de dietas;
- vídeos de ejercicios propios;
- veinte deportes diferentes.

Estas funciones podrán añadirse posteriormente si existe tiempo.

---

## 17. Fases de desarrollo

| Fase | Objetivo |
| --- | --- |
| 0 | Redefinición del producto y organización |
| 1 | Arquitectura y navegación base |
| 2 | Sistema visual de SWNL |
| 3 | Registro e inicio de sesión |
| 4 | Onboarding y perfil deportivo |
| 5 | Dashboard adaptable |
| 6 | Persistencia con Room y DataStore |
| 7 | Gimnasio: ejercicios y rutinas |
| 8 | Gimnasio: ejecución de entrenamiento |
| 9 | Historial y progreso |
| 10 | Running |
| 11 | Fútbol |
| 12 | Nutrición |
| 13 | Perfil, ajustes y ampliaciones |
| 14 | Testing, accesibilidad y pulido |
| 15 | Preparación de la defensa |

---

## 18. Filosofía de desarrollo

El proyecto se desarrollará mediante incrementos pequeños.

Cada fase deberá:

1. tener un objetivo concreto;
2. desarrollarse en una rama;
3. compilar correctamente;
4. mantener los tests existentes;
5. añadir tests cuando proceda;
6. revisarse antes de integrarse;
7. terminar mediante Pull Request.

No se avanzará implementando múltiples sistemas grandes simultáneamente.

La prioridad será disponer siempre de una aplicación estable y defendible.

---

## 19. Estado y próximo paso

Actualizado el 10 de diciembre de 2026: ejecución de rutinas guardadas,
registro por serie, recuperación de sesiones activas, botones por sección y
calendario de nutrición integrados en `develop` mediante PR #19 (`92ad83f`).
Gitflow, Android e iOS superados. Ver
[ejecución de rutinas](docs/desarrollo/ejecucion-rutinas.md).

Metas deportivas y separación de textos/controles integradas mediante PR #20
(`744b0cd`), con Gitflow, Android e iOS superados. Ver
[metas deportivas](docs/desarrollo/metas-deportivas.md).

Bloque actual: `features/accesibilidad-interfaz` (fase 14), navegación adaptable
al tamaño de letra, controles legibles y semántica de encabezados y acciones.
Autorizado para commit y publicación; integración pendiente de CI y revisión. Ver
[accesibilidad de la interfaz](docs/desarrollo/accesibilidad-interfaz.md).

Revisado el 30 de noviembre de 2026.

**Integración combinada validada localmente:** `origin/develop` incluye el trabajo de Alberto
(PR #15, `255f90c`): registros específicos por deporte, ejercicios, métricas y
Progreso. La rama local conserva la agenda, estados y gráfica de Javier
(`072c88b`). Ambos trabajos están combinados, con importación de ambas bases y
92 pruebas Android superadas. El usuario autoriza commit y PR a `develop`,
condicionada a superar Gitflow, Android e iOS en CI. Ver
[integración de entrenamientos](docs/desarrollo/integracion-entrenamientos.md).
Los apartados siguientes describen la evolución previa; el documento de
integración recoge el alcance combinado actual.

- Fases 0–1: alcance para gimnasio, running y fútbol, arquitectura y navegación.
- Fase 2: sistema visual inicial (PR #7–8) y ampliación de Alberto (PR #10).
  La app utiliza `core/design`; los formularios conservan componentes de
  `core/designsystem`. No crear un tercer sistema visual.
- Fase 3: Supabase Auth (PR #9) e integración con las pantallas (PR #11).
- Fase 4: onboarding y perfil deportivo local por usuario (PR #12, merge
  `775c1d1`). Datos personales, objetivo y deporte; recuperación del perfil,
  errores de almacenamiento y separación entre cuentas. Aún sin sincronización
  entre dispositivos ni edición del perfil desde la interfaz.
- Fase 5: primer bloque integrado en `develop` mediante PR #13 (merge `e7bf27d`).
  Inicio tiene pantalla propia, contenido y acentos por deporte, objetivo del
  perfil y accesos a Entrenar/Perfil. Las métricas muestran su indisponibilidad;
  no se inventan sesiones, ritmos ni porcentajes de progreso.

- Fase 6: preferencias de unidades integradas por PR #14 (merge `11cc0b1`).
  DataStore guarda unidades por cuenta; Perfil permite presentar altura
  y peso en cm/kg o in/lb. El perfil conserva sus valores originales en cm/kg y
  sigue en su almacenamiento seguro actual. El onboarding y el deporte no se
  duplican en DataStore.

- Fase 6: base Room de sesiones en `features/persistencia-entrenamientos`,
  guardada en el commit local `2c6e3cf` (sin push). Incluye guardar, consultar por deporte, actualizar y
  borrar por cuenta; esquema inicial versionado y pruebas con SQLite real.
  Se está añadiendo en la misma rama un diario con listado, registro básico y
  detalle con borrado confirmado. Estas pantallas están guardadas en el commit local `ca8d3ed`, sin push.
  El dashboard se conecta ahora al diario: última sesión, sesiones y duración
  total por deporte y cuenta. Dashboard guardado en el commit local `73b6252`, sin push.

Por petición del usuario se adelanta la captura básica de sesiones terminadas:
título, duración en minutos y notas, para el deporte del perfil. El inicio se
calcula restando la duración al momento de guardado; las fechas se muestran en UTC.
No incluye edición de fechas, cronómetro ni series.

Rendimiento percibido opcional (1–5) guardado localmente en `5ee2893`, sin push. Puede registrarse al crear una sesión o modificarse/quitarse en su
detalle. El dashboard muestra media y número de sesiones valoradas para cada
deporte. Room pasa a versión 2 con migración que conserva las sesiones antiguas
sin valoración. No se interpreta como intensidad ni se infieren valores ausentes.

Por petición del usuario, se amplía Entrenar con agenda y estados explícitos:
programadas, activas e historial. Creación guiada en tres pasos, fecha/hora local,
inicio y finalización manuales. Solo se valoran sesiones finalizadas; las métricas
y la gráfica del dashboard excluyen sesiones pendientes. Room versión 3 migra los
registros anteriores como completados, conservando sus valoraciones. Este bloque
queda sin commit para revisión. No incluye recordatorios ni notificaciones.

El siguiente bloque será ejercicios y rutinas de gimnasio (fase 7). La ejecución
guiada y las series llegarán en la fase 8; después se conectarán métricas reales al
dashboard. La base de datos se ampliará mediante migraciones para conservar las
sesiones existentes. Estas partes de la fase 5 siguen pendientes.

Consultar [persistencia de entrenamientos](docs/desarrollo/persistencia-entrenamientos.md),
[preferencias de unidades](docs/desarrollo/preferencias-unidades.md),
[dashboard](docs/desarrollo/dashboard.md),
[onboarding](docs/desarrollo/onboarding.md) y
[entorno local](docs/desarrollo/supabase-local.md).

Se mantienen los tests existentes de autenticación y perfil. La prueba manual de
iOS (enlaces, Keychain e interfaz), lectores de pantalla y tamaños ampliados sigue
siendo necesaria; compilar y pasar tests en CI no sustituye esas comprobaciones.

La antigua rama `features/definir-deportes` conserva un prototipo sin integrar y
no forma parte del MVP actual. No reutilizarlo como base para este dashboard.
