# Arquitectura de SWNL

## Arquitectura seleccionada

SWNL utilizará una arquitectura basada en:

**MVVM + Repository + separación por capas.**

El proyecto utiliza Kotlin Multiplatform y Compose Multiplatform, por lo que
se intentará compartir entre Android e iOS el mayor número posible de componentes.

---

## Objetivos

La arquitectura debe permitir:

- separar interfaz y lógica;
- facilitar pruebas;
- evitar dependencias directas entre pantallas y almacenamiento;
- compartir código Android/iOS;
- permitir añadir nuevos deportes;
- facilitar el trabajo simultáneo de varios desarrolladores.

---

## Capas

### Presentation

Responsabilidad:

Presentar información y recibir interacciones del usuario.

Contendrá:

- pantallas Compose;
- componentes;
- navegación;
- ViewModels;
- UiState;
- eventos de interfaz.

La UI no accederá directamente a Room, DataStore o servicios remotos.

---

### Domain

Responsabilidad:

Representar el negocio de SWNL.

Contendrá:

- modelos;
- reglas;
- validaciones;
- lógica deportiva;
- interfaces de repositorios cuando sea conveniente.

Ejemplos de modelos futuros:

- UserProfile;
- SportType;
- Goal;
- Workout;
- Exercise;
- Routine;
- TrainingSession.

El dominio no debe depender de componentes visuales.

---

### Data

Responsabilidad:

Obtener y guardar información.

Contendrá:

- implementaciones de repositorios;
- Room;
- DataStore;
- autenticación;
- servicios externos.

La capa Presentation no conocerá qué tecnología concreta utiliza Data.

---

## Flujo

El flujo habitual será:

UI
↓
ViewModel
↓
Repository
↓
Fuente de datos

Los datos regresarán siguiendo el camino inverso.

Repository
↓
ViewModel
↓
UiState
↓
UI

---

## MVVM

### View

Las pantallas Compose representan la View.

Su responsabilidad será:

- mostrar UiState;
- enviar acciones del usuario.

Ejemplo:

El usuario pulsa "Guardar entrenamiento".

La pantalla no guarda directamente el entrenamiento.

Envía el evento al ViewModel.

---

### ViewModel

El ViewModel:

- mantiene el estado;
- procesa eventos;
- valida información cuando corresponde;
- llama a repositorios;
- actualiza UiState.

El estado se expondrá mediante StateFlow cuando sea apropiado.

---

### Model

El Model representa los datos y reglas del dominio.

No debe contener dependencias visuales.

---

## Repository

Los repositorios actuarán como frontera entre la lógica y las fuentes de datos.

Ejemplo futuro:

WorkoutRepository

podrá ofrecer operaciones como:

- guardar entrenamiento;
- consultar entrenamientos;
- eliminar entrenamiento;
- observar historial.

El consumidor no necesita saber si los datos vienen de Room o de otro origen.

---

## Persistencia

### Room

Se utilizará para información estructurada y relacionada.

Ejemplos:

- ejercicios;
- rutinas;
- entrenamientos;
- series;
- registros deportivos;
- nutrición;
- progreso.

### DataStore

Se utilizará para preferencias simples.

Ejemplos:

- tema;
- unidades;
- configuración;
- onboarding completado.

---

## Autenticación

La autenticación se implementará mediante un servicio compatible con la
estrategia multiplataforma del proyecto.

La elección definitiva se realizará en la fase de autenticación.

La interfaz y los ViewModels dependerán de una abstracción de repositorio, evitando
acoplar la aplicación directamente a un proveedor.

---

## Dependencias

Inicialmente se evitará introducir un framework complejo de inyección de dependencias.

Se utilizará composición manual mediante un contenedor de dependencias sencillo.

Si la complejidad aumenta, podrá evaluarse una solución multiplataforma.

---

## Organización prevista

La estructura evolucionará progresivamente hacia:

```text
com.app.swnl

app/
core/
data/
domain/
feature/