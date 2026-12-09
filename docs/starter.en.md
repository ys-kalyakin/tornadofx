# Starter application

The `samples/starter` project is a small, copyable TornadoFX application. It
uses the current `io.github.ys-kalyakin:tornadofx` coordinates, Kotlin, and the
OpenJFX Gradle plugin, and it includes a headless UI test.

## Prerequisites

- JDK 17 or newer (JDK 21 recommended)
- No separate Gradle installation; the project ships a pinned wrapper

## Run it

From the repository root:

```bash
cd samples
./gradlew :starter:run
```

On Windows use `gradlew.bat`:

```bat
cd samples
gradlew.bat :starter:run
```

The starter resolves TornadoFX `2.1.2` from Maven Central by default. To run it
against a locally published snapshot, override the version:

```bash
./gradlew :starter:run -PtornadofxVersion=2.1.3-SNAPSHOT
```

The version is declared in `samples/gradle.properties`, so you can also edit it
there when you copy the project.

## Test it

```bash
./gradlew :starter:test
```

The test runs on TestFX with the Monocle headless toolkit, so it works on a
machine without a display. Linux CI runs this test with the same settings;
Windows and macOS CI only build the samples.

## Use it as a template

Copy `samples/starter` into your own directory, keep `src/main/kotlin` and
`src/test/kotlin`, and adjust:

- `application.mainClass` in `build.gradle.kts`
- the package names
- `tornadofxVersion` in `gradle.properties`

The project uses the standard Gradle `application` plugin, so the usual
`installDist`, `distZip`, and `run` tasks are available. For a native runtime
image and installer, see the [packaging guide](packaging.md).

## Layout

```text
samples/starter/
├── build.gradle.kts
├── gradle.properties       # shared sample properties
└── src/
    ├── main/kotlin/com/example/starter/StarterApp.kt
    ├── main/resources/Messages.properties
    └── test/kotlin/com/example/starter/StarterViewTest.kt
```

The shared `samples/build.gradle.kts` applies Kotlin, OpenJFX, and the
`application` plugin to every sample. The starter only adds its main class.
