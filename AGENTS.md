# Workflow de desarrollo de SWNL

Estas instrucciones se aplican a todo el repositorio y a los agentes que trabajen en él.

## Proyecto

- Aplicación Kotlin Multiplatform para Android e iOS, construida con Kotlin Toolchain.
- `androidApp/`: aplicación Android.
- `iosApp/`: aplicación iOS y proyecto Xcode.
- `shared/`: código, recursos y tests compartidos y específicos de plataforma.
- Usar los wrappers versionados `./kotlin` (Linux/macOS) o `kotlin.bat` (Windows).

## Ramas y Gitflow

Se seguirá Gitflow. Los prefijos indicados aquí tienen prioridad sobre cualquier
prefijo genérico del agente, como `codex/`.

La rama de producción actual es `master`. Si el proyecto adopta `main`, esa rama
asumirá el mismo papel. No mantener dos ramas de producción ni renombrarlas sin
petición del usuario.

| Rama | Se crea desde | Finalidad | Se integra en |
| --- | --- | --- | --- |
| `master` o `main` | — | Versiones estables publicables | — |
| `develop` | Rama de producción | Integración del desarrollo de la siguiente versión | `release/<version>` |
| `features/<nombre>` | `develop` | Funcionalidades, mejoras, refactorizaciones y correcciones ordinarias | `develop` |
| `release/<version>` | `develop` | Estabilización, correcciones y preparación de una versión | Producción y `develop` |
| `hotfix/<nombre>` | Rama de producción | Correcciones urgentes de la versión en producción | Producción y `develop`, o la release activa |

- Crear `develop` desde la rama de producción cuando sea necesario si todavía no existe.
- Usar nombres breves y descriptivos; usar guiones para separar palabras.
- Hacer los commits de desarrollo en la rama de trabajo pertinente. No desarrollar
  funcionalidades directamente en `develop` ni en producción.
- Mantener los commits centrados en un cambio y con mensajes que describan su propósito.
- Las releases admiten estabilización y preparación de versión; las funcionalidades
  nuevas continúan en `features/` y `develop`.
- Integrar las ramas de Gitflow mediante merges con `--no-ff` para conservar su historia.
  No usar squash ni rebase sobre ramas compartidas salvo petición explícita.
- Al finalizar una release o un hotfix, etiquetar el commit de producción con
  `v<version>`. Si la versión no está definida, pedir ese dato antes de finalizar
  la publicación; no inventar una versión.
- Si hay una release activa al finalizar un hotfix, integrar también el hotfix en
  esa release. Su cierre lo llevará a `develop`; adelantar esa integración en
  `develop` cuando sea necesaria para el desarrollo en curso.

## Peticiones de merge

Cuando el usuario diga que quiere mergear a una rama, ejecutar el recorrido de
Gitflow necesario para llegar a ella. No exigir que enumere cada paso intermedio.

- **Feature a `develop`:** validar e integrar `features/<nombre>` en `develop`.
- **Feature a producción:** integrar primero en `develop`, crear o utilizar la
  release pertinente, estabilizarla y validarla, integrarla en producción,
  etiquetar la versión e integrar la release de vuelta en `develop`.
- **Release a producción:** validar, integrar en producción, etiquetar e integrar
  también en `develop`.
- **Hotfix a producción:** validar, integrar en producción, etiquetar y propagar la
  corrección a `develop` o a la release activa según las reglas anteriores.

Antes de realizar el recorrido:

1. Inspeccionar la rama actual, los cambios locales, las ramas existentes y el
   estado remoto. Actualizar las referencias remotas cuando haya acceso a la red.
2. Preservar el trabajo del usuario. No descartar cambios, hacer `reset --hard`,
   sobrescribir archivos ni crear un stash silenciosamente para facilitar el merge.
3. Comprobar qué cambios entrarán en la rama de destino. Una release desde `develop`
   incluye todo su contenido: si hay trabajo ajeno a lo solicitado cuya inclusión
   no esté clara, aclarar el alcance antes de integrarlo en producción.
4. Resolver los conflictos respetando ambas intenciones. Preguntar únicamente
   cuando haya una decisión funcional que no se pueda deducir del contexto.
5. Validar el resultado de las integraciones antes del push. Informar de las ramas,
   commits, etiquetas y comprobaciones realizadas, así como de cualquier bloqueo.

Una petición de merge autoriza el recorrido de PRs e integraciones necesario.
Publicar las ramas necesarias cuando el usuario lo haya autorizado en el contexto
de la tarea; respetar siempre las comprobaciones obligatorias de GitHub.
No hacer force-push ni reescribir el historial remoto sin autorización explícita.
No borrar ramas con trabajo pendiente de integrar o publicar.

## Revisión del usuario antes de publicar cambios

- Desarrollar y validar cada bloque en su rama de trabajo, dejando los cambios sin
  commit para que el usuario pueda revisarlos.
- No crear commits, publicar cambios ni abrir o integrar PRs del bloque hasta que
  el usuario dé una orden explícita. «Continúa» autoriza seguir desarrollando, no
  sustituye esa orden de commit.
- Se pueden borrar ramas de funcionalidades ya integradas y sin trabajo pendiente.
  Conservar siempre las ramas activas o con commits sin integrar; esta autorización
  no incluye eliminar ramas de producción, integración, releases o hotfixes.

## Tests antes del push y del merge

**Antes del push deben pasar todos los tests ejecutables en el entorno local.
Antes del merge deben pasar todos los tests de Android e iOS en GitHub Actions.**
La regla se aplica también a documentación, configuración, releases y hotfixes.

- Mantener los tests existentes y añadir o actualizar tests cuando cambie el
  comportamiento. Incorporar tests de regresión para errores cuando sea viable.
- En Linux/Windows, ejecutar `./kotlin test -p android` o
  `kotlin.bat test -p android` antes de subir cambios.
- En macOS con las herramientas necesarias, ejecutar además
  `./kotlin test -p iosSimulatorArm64`. `./kotlin test` permite ejecutar la suite
  completa en un entorno compatible. Para comprobaciones parciales durante el
  desarrollo se puede añadir `-m <modulo>`.
- Desde Linux se permite subir una rama con iOS pendiente, indicando que su
  validación corresponde a CI. La falta de macOS no bloquea ese push.
- Un fallo en tests ejecutables localmente sí bloquea el push: corregirlo y repetir
  la validación. No desactivar, eliminar ni relajar tests para obtener un verde.
- Antes de integrar una PR, exigir resultados satisfactorios de `Gitflow`,
  `Android tests` e `iOS tests` sobre la versión actual de la PR y su integración
  con la rama destino. No mergear con comprobaciones pendientes, fallidas o canceladas.
- Después de cambiar código o resolver conflictos, volver a validar el estado final.
- Registrar los comandos, resultados y suites pendientes; no afirmar que pasan
  pruebas que no se han ejecutado. Un comando que omita una plataforma no la valida.

## GitHub y pull requests

- Publicar las ramas de trabajo y abrir PRs hacia el destino previsto por Gitflow.
- Realizar las integraciones en `develop`, producción y releases mediante PRs y
  merge commits, una vez superadas las comprobaciones. El recorrido descrito arriba
  se ejecuta mediante estas PRs; no mediante pushes directos a ramas protegidas.
- No exigir aprobaciones de otros colaboradores mientras el proyecto sea individual.
  Revisar siempre el diff, los tests y las conversaciones antes de integrar.
- Mantener bloqueados el force-push y el borrado de ramas protegidas.
- La CI valida el origen/destino y que ambas ramas pertenezcan a este repositorio.
  Aun así, revisar manualmente la base real de cada rama y el alcance de su contenido.
- Los merges de sincronización desde producción a `develop` o a una release activa
  están permitidos para devolver correcciones ya publicadas.
- No eliminar automáticamente ramas después de una PR: una release o un hotfix
  puede necesitar integrarse en más de un destino.
- Los workflows viven en `.github/workflows/`. La plantilla Markdown de PR se
  retiró para la entrega; redactar las descripciones directamente. Cualquier cambio en los workflows debe mantener
  obligatoria la validación de ambas plataformas.

## Higiene del repositorio

- Respetar `.gitignore`: no versionar `.idea/`, cachés, compilados, configuración
  local, variables de entorno privadas ni claves de firma.
- Revisar el diff y ejecutar `git diff --check` antes de preparar un commit.
- Incluir únicamente cambios relacionados con la tarea; conservar el trabajo ajeno.

## Preparación de la entrega académica

- Por petición del usuario, al preparar la integración de la release en `master`,
  eliminar los archivos `.md` del proyecto salvo `README.md` y `AGENTS.md` de la
  raíz. No ejecutar esta limpieza durante el desarrollo previo.
- Antes de eliminarlos, consolidar en el README la información necesaria para
  configurar, compilar, ejecutar, demostrar y probar la app, las fuentes y
  atribuciones de recursos y las limitaciones reales. Corregir los enlaces que
  apunten a documentos eliminados; conservar las evidencias del proceso en Git.
- La limpieza incluye la plantilla Markdown de PR y los README secundarios;
  no eliminar dependencias, cachés ni archivos externos al proyecto.
- Preparar un `.txt` con el enlace al repositorio, la memoria PDF con los diez
  apartados del enunciado y los recursos de demostración. La memoria identifica
  la app y el número de grupo, sin nombres de integrantes; los autores se
  identifican en el README. No inventar contribuciones ni evidencias históricas.
- Confirmar la versión antes de cerrar la release y registrar etiqueta y commit
  entregados. La limpieza documental no exime de los tests y PRs de Gitflow.
- El enunciado contiene indicaciones contradictorias sobre incluir el enlace al
  repositorio dentro de la memoria. Mantener el `.txt` separado y resolver esta
  ambigüedad con el usuario antes de dar la memoria por definitiva.
