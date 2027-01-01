This is a Kotlin Multiplatform project targeting Android, iOS.

* [/iosApp](./iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/shared](./shared/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./shared/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./shared/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./shared/src/jvmMain/kotlin)
    folder is the appropriate location.

### Red, persistencia dual y secretos

| Módulo | Dónde se abre | Código |
|---|---|---|
| Publicaciones (GET y PUT a JSONPlaceholder) | Perfil → Publicaciones (API REST) | `shared/src/commonMain/.../network` |
| Interruptor SQL (Room) / NoSQL (Couchbase Lite) | Barra superior de Explorar y Mis reportes | `.../data` en `commonMain` y `androidMain` |
| SharedPreferences, DataStore y EncryptedSharedPreferences | Perfil → Gestión de Secretos y Configuración | `.../secrets` en `commonMain` y `androidMain` |
| Mapa interactivo de OpenStreetMap (sin clave de API) | Mapa, y selector de ubicación al crear un reporte | `shared/src/commonMain/.../map` |

El mapa parte de un punto de referencia fijo en Quito; la app no usa el GPS.
Las publicaciones muestran textos de ejemplo, porque JSONPlaceholder solo devuelve texto de relleno.
En iOS, los reportes y los secretos se guardan solo en memoria por ahora.
La presentación del taller está en [docs](./docs).

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :androidApp:assembleDebug`
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :shared:testAndroidHostTest`
- iOS tests: `./gradlew :shared:iosSimulatorArm64Test`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…