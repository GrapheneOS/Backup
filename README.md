# Backup

A Kotlin Multiplatform application with a shared Compose UI. For now the
Android 17 (API 37) app opens on the Start screen, and the Chromium WebAssembly
build displays the app title.

`:ui` holds the shared screens, `:app:android` and `:app:web` start them, and
`:source:d2d` links this device to the other phone over USB.

## Build and checks

Start Gradle with JDK 17 or newer. The build itself runs on JDK 25, which
`gradle/gradle-daemon-jvm.properties` selects and Gradle downloads when it is missing.
Install Android SDK Platform 37.1 (`platforms;android-37.1`).
The app's minimum and target SDK are both API 37. The Wasm tests run in headless Chrome.

Before committing, run the Gradle tasks used by CI.

```sh
./gradlew :app:android:assembleDebug
./gradlew :app:android:assembleRelease
./gradlew :app:web:wasmJsBrowserDistribution
./gradlew check
```

## Dependency verification

`gradle/verification-metadata.xml` pins the SHA-512 checksum of every artifact the build
downloads, and Gradle fails the build when an artifact has no checksum or a different one.
After changing a dependency or a plugin, regenerate the file with the init script from
[GrapheneOS app-docs](https://github.com/GrapheneOS/app-docs/tree/main/scripts), and run
the CI tasks in the same invocation:

```sh
./gradlew \
  --no-daemon \
  --no-configuration-cache \
  -I $PATH_TO_APP_DOCS/scripts/gradle-dependency-verification-artifacts.init.gradle.kts \
  --write-verification-metadata sha512 \
  resolveDependencyVerificationArtifacts \
  :app:android:assembleDebug \
  :app:android:assembleRelease \
  :app:web:wasmJsBrowserDistribution \
  check
```

The init script resolves dependency configurations, the Android host tools, the Compose
resource archives and Skiko runtime that the Wasm build reads, and the Node.js, Yarn and
Binaryen distributions it downloads. Node.js and Binaryen are recorded for Linux, macOS and
Windows on x64 and Arm, so the file works on each of these hosts whichever one runs the
command. Binaryen publishes no build for Windows on Arm.

Review `git diff -- gradle/verification-metadata.xml`, then check the file:

```sh
./gradlew \
  --no-daemon \
  --no-configuration-cache \
  -I $PATH_TO_APP_DOCS/scripts/gradle-dependency-verification-artifacts.init.gradle.kts \
  checkDependencyVerificationHashes
```
