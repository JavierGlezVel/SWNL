This is a Kotlin Multiplatform project targeting Android, iOS, built with the [Kotlin Toolchain](https://kotlin-toolchain.org/dev/).

- [/androidApp](./androidApp) contains the Android application.
- [/iosApp](./iosApp) contains the iOS application.
- [/shared](./shared) holds the code shared across your applications — Compose UI, business logic, and platform-specific implementations. [src](./shared/src) is for common code; the sibling `src@<platform>` folders (for example `src@android`) hold code compiled only for the platform named in the folder.

The `kotlin` (macOS/Linux) and `kotlin.bat` (Windows) scripts in the project root are self-bootstrapping wrappers for the Kotlin Toolchain: they download the pinned toolchain version on first use, so no separate installation is required. Build the whole project with `./kotlin build`.

### Running

Use the run configurations provided by the run widget in your IDE's toolbar. You can also run each module from the command line:

- Android app: `./kotlin run -m androidApp`
- iOS app: `./kotlin run -m iosApp`

### Testing

Run the project's tests with `./kotlin test`, or `./kotlin test -m <module>` for a single module.

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html), [Kotlin Toolchain](https://kotlin-toolchain.org/dev/), [Compose Multiplatform](https://kotlinlang.org/compose-multiplatform/).

### Autenticación local

Registro, acceso y recuperación utilizan Supabase Auth. Consulta
[la guía de Supabase local](docs/desarrollo/supabase-local.md) para arrancar Docker,
configurar la app y probar los correos en el buzón local.

### Demostración y estado del MVP

Consulta el [recorrido de demostración](docs/desarrollo/demostracion-mvp.md)
para arrancar Android, probar las funciones y revisar las limitaciones.
El [plan](PLAN_DESARROLLO.md#19-estado-y-pendientes-reales) registra los pendientes.
Los tests del entorno local se ejecutan con
`python3 -m unittest discover -s scripts/tests -v` (Python 3.11+).
