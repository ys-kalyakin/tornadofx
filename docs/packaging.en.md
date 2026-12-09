# Packaging a TornadoFX application

`samples/packaging` is a small modular application used to verify the
distribution recipe. It has a `module-info.java`, an FXML view, a type-safe
stylesheet, and an i18n bundle. The Gradle build turns it into a self-contained
application image with `jlink` and `jpackage`.

## Prerequisites

- JDK 17 or newer, with `jlink` and `jpackage` (JDK 21 recommended)
- Linux: no extra tools for an app image; `fakeroot`/`dpkg` are only needed for
  `.deb`/`.rpm` installers
- Windows: the JDK tools, plus the WiX Toolset if you later build an `.msi`
- macOS: the JDK tools, plus Xcode command-line tools if you later build a
  `.dmg`

The sample targets the supported JDK/JavaFX versions from
`samples/gradle.properties` and uses the current
`io.github.ys-kalyakin:tornadofx` artifact.

## Build the runtime image

From the repository root:

```bash
cd samples
./gradlew :packaging:jlink
```

The task produces a self-contained distribution:

```text
samples/packaging/build/image/
├── bin/packaging          # launcher (packaging.bat on Windows)
├── lib/                   # application, TornadoFX, Kotlin, and other jars
└── runtime/               # jlink runtime with JavaFX modules
```

Start it directly:

```bash
./packaging/build/image/bin/packaging
```

The launcher uses the bundled runtime, so it does not need a separate JDK or a
JavaFX installation. The `verifyPackaging` task checks that the runtime
contains `javafx.controls` and `javafx.fxml`, and that the application jar
still contains `module-info.class`, `main.fxml`, and `Messages.properties`.

## Build the application image

```bash
./gradlew :packaging:jpackage
```

The output is an app image:

```text
samples/packaging/build/jpackage/TornadoFXPackaging/
├── bin/TornadoFXPackaging  # Linux
├── TornadoFXPackaging.exe  # Windows
└── lib/
```

On macOS the output is `TornadoFXPackaging.app`. The sample uses
`jpackage --type app-image`; it does not build native installers. For an
installer, add the platform format (`--type msi`, `--type deb`, `--type dmg`,
and so on) and the platform tools listed above.

To run against a local snapshot, pass the version to either task:

```bash
./gradlew :packaging:jlink :packaging:jpackage -PtornadofxVersion=2.1.3-SNAPSHOT
```

## How the recipe works

`jlink` links the JDK and the JavaFX modules named in the `--add-modules`
option. TornadoFX itself is an automatic module, and the JDK `jlink` tool
cannot link automatic modules, so the application, TornadoFX, Kotlin, and the
other runtime jars are placed in `lib/` and started from the classpath by the
bundled runtime launcher. The modular `module-info.java` is still compiled and
shipped for consumers that run the application on the module path.

The app image therefore contains:

- the JDK modules required by the launcher and JavaFX
- the JavaFX modules used by the application
- the application jar with FXML, messages, and compiled stylesheets
- the TornadoFX and Kotlin runtime jars

## Resources

The packaging sample loads `/com/example/packaging/main.fxml` with
`FXMLLoader`, reads `Messages.properties`, and applies a type-safe
`Stylesheet`. The `verifyPackaging` task fails if a required module or resource
is removed, so CI catches a broken recipe before release.

## Signing and notarization

Signing and notarization are follow-ups, not part of this recipe:

- Windows: sign the app image or MSI with a code-signing certificate before
  distribution.
- macOS: sign the `.app` with a Developer ID certificate and notarize it with
  `notarytool` before distribution.
- Linux: package the app image in your distribution's format and sign the
  repository metadata.

## CI

The samples CI job installs the core snapshot and builds the samples on
Ubuntu, Windows, and macOS; the Linux job also runs the UI tests. The packaging
job builds the app image and starts it with `--smoke` so a missing module or
resource fails the job.
