# Showcase application

`samples/showcase` is a reference application that exercises the current
TornadoFX API. Read it when you need a working example of a feature rather than
a snippet in isolation.

## Run it

```bash
cd samples
./gradlew :showcase:run
```

To run against a locally published snapshot:

```bash
./gradlew :showcase:run -PtornadofxVersion=2.1.3-SNAPSHOT
```

## What it demonstrates

- **Views and dependency injection** — `ShowcaseView` injects a `Controller`
  and a `Rest` client.
- **Type-safe builders and CSS** — the UI is built with `vbox`, `hbox`,
  `label`, `textfield`, and `button`; a `Stylesheet` adds a reusable card
  class.
- **Async** — the “Run async task” button uses `runAsync` and the `ui`
  callback so the FX thread stays responsive.
- **REST and serialization** — the REST section configures a `Rest` base URI,
  shows a `JsonModelAuto` model, and serializes a `@Serializable` DTO with
  kotlinx.serialization.
- **Workspace and Wizard** — the app uses `WorkspaceApp`; the “Open wizard”
  button opens a two-page `Wizard` with per-page completion.
- **Custom controls** — the `SqueezeBox` control is built with `squeezebox`
  and `titledpane`.

## Test it

```bash
./gradlew :showcase:test
```

`ShowcaseSmokeTest` opens the initial screen with TestFX and the Monocle
headless toolkit. Windows and macOS CI only build the samples; the Linux job
runs the UI tests headless.

## Keep it current

The showcase is compiled and tested in CI on every change. When a framework
API changes, update the example here instead of letting the documentation drift.
The examples use the current `io.github.ys-kalyakin:tornadofx` coordinates and
the supported Kotlin/JavaFX versions from `samples/gradle.properties`.
