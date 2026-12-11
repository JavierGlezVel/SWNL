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

## 19. Estado y pendientes reales

Revisado el 10 de diciembre de 2026. Este resumen sustituye las notas de trabajo
antiguas que todavía presentaban como pendientes funciones ya integradas.

### Disponible en develop

| Área | Estado |
| --- | --- |
| Acceso y perfil | Registro, acceso, recuperación, onboarding, edición del perfil y unidades por cuenta. Supabase local para autenticación. |
| Diario | Sesiones activas, programadas y finalizadas, fecha/hora local, valoración y resultados por deporte. |
| Gimnasio | Rutinas reutilizables, ejecución por series, recuperación de sesión activa, volumen y marcas. |
| Running | Distancia, duración, ritmo, historial y metas de sesiones, tiempo o distancia. |
| Fútbol | Registro de sesiones, nombres sugeridos por tipo, duración, notas, esfuerzo y evolución. |
| Nutrición | Comidas, agua, objetivos manuales y calendario mensual. |
| Progreso | Métricas reales, historial, gráfica de rendimiento y metas por cuenta/deporte. |
| Persistencia | Room 8 en develop; migraciones a 9 y 10 en revisión, con peso y valoraciones de fútbol y separación por cuenta. Datos deportivos locales, sin sincronización entre dispositivos. |

Referencias recientes: PR #19 (`92ad83f`, rutinas y controles), PR #20 (`744b0cd`,
metas y espaciado). Ambas superaron Gitflow, Android e iOS.

### Bloques en curso

- **Accesibilidad:** commit `6de1fdb`, publicado en `features/accesibilidad-interfaz`,
  [PR #21](https://github.com/JavierGlezVel/SWNL/pull/21), integrada en `develop`
  (`cdef61e`) con Gitflow, Android e iOS superados.
  Navegación con etiquetas completas al ampliar texto, controles y semántica.
- **Edición del diario:** `features/edicion-sesiones`, [PR #22](https://github.com/JavierGlezVel/SWNL/pull/22), integrada en
  `develop` (`cab8e01`) con Gitflow, Android e iOS superados.
  Reprogramar y corregir nombre, fecha, duración y notas sin perder resultados.
  En una sesión activa solo se modifica nombre/notas, conservando el cronómetro.
  Ver [edición de sesiones](docs/desarrollo/edicion-sesiones.md).

- **Gráficas de Progreso:** implementadas en `features/validacion-mvp`, autorizadas para publicación.
  Filtros de 7/30/90 días, evolución por deporte y valores consultables como texto.
  Ver [detalle y validación](docs/desarrollo/graficas-progreso.md).

### Lista de cierre, por orden

1. Revisar y validar las nuevas gráficas de Progreso antes de publicar el bloque.
   La edición del diario ya está integrada. El [historial de peso corporal](docs/desarrollo/peso-corporal.md)
   está implementado en el bloque actual, pendiente de revisión. Las [valoraciones físicas/técnicas de fútbol](docs/desarrollo/valoraciones-futbol.md)
   y sus gráficas ya están implementadas localmente, pendientes de revisión y publicación.
   El siguiente paso es la validación final, no añadir nuevas funcionalidades.
2. Accesibilidad integrada: continuar la revisión manual de lectores de pantalla.
3. Recorrer de principio a fin en Android registro, confirmación por correo,
   recuperación de contraseña, reinicio de la app, cambio de cuenta, los tres
   deportes, rutinas, metas y nutrición. Registrar evidencia y corregir fallos.
4. Repetir en iOS los enlaces de autenticación, persistencia segura y recorridos
   principales. Requiere macOS/dispositivo Apple; la CI no valida toda la interfaz.
5. Revisión auditiva con TalkBack/VoiceOver y texto ampliado. La revisión visual
   Android al 100 % y 150 % ya se hizo para accesibilidad; no sustituye al lector.
6. Guía de [demostración/defensa](docs/desarrollo/demostracion-mvp.md) preparada
   en `features/validacion-mvp`, pendiente de revisión. El mismo bloque corrige
   el arranque local para leer los puertos reales de Supabase.
7. Configurar el [servidor accesible para la APK](docs/desarrollo/apk-y-servidor.md).
   Docker local no sirve para distribuirla de forma independiente.
8. Preparar la release, definir su versión con el usuario, validar y publicar
   mediante el recorrido Gitflow. No hay todavía una versión de release acordada.

GPS, mapas, smartwatch, sincronización entre dispositivos y nuevos deportes siguen
fuera del MVP. No son bloqueos para cerrar esta primera versión.

La rama `features/definir-deportes` conserva un prototipo ajeno a este bloque;
no eliminarla ni usarla como base de estas funciones.

Consultar también [entorno local](docs/desarrollo/supabase-local.md),
[integración de entrenamientos](docs/desarrollo/integracion-entrenamientos.md),
[rutinas](docs/desarrollo/ejecucion-rutinas.md),
[metas](docs/desarrollo/metas-deportivas.md) y
[accesibilidad](https://github.com/JavierGlezVel/SWNL/pull/21).
