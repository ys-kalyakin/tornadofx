# Proposal

## Why

The framework is usable as a dependency, but not yet easy to start or ship. There is no maintained starter: the README points at an upstream Maven archetype that still uses the old `no.tornado` coordinates, and there is no jlink/jpackage recipe. New users must assemble the build, module path, test setup, and native packaging themselves, while the fork's own examples live in tests instead of a showcase they can run and copy.

## What Changes

- Add a runnable Gradle Kotlin DSL starter using the current `io.github.ys-kalyakin:tornadofx` coordinates, the supported JDK/JavaFX/Kotlin versions, a minimal `App`/`View`, and a headless TestFX test. The starter must build and test from a clean checkout in CI.
- Add a reference showcase application covering the framework's core areas — views and DI, type-safe builders and CSS, async and coroutines, REST and serialization, Workspace/Wizard, and custom controls — and compile/test it in CI so examples stay current.
- Document and verify a jlink/jpackage path: build a modular runtime image and a native installer from the starter/showcase on the supported platforms, including required JVM flags and resources.
- Add onboarding, showcase, and packaging pages to the documentation site in both languages, and update the README to point at them instead of the old upstream archetype.
- Keep version alignment explicit in the starter. Publishing a BOM is out of scope for this change.

## Capabilities

### New Capabilities

- `project-starter`: a runnable, CI-verified starter and reference application built on the current artifact and supported stack.
- `application-packaging`: a supported jlink/jpackage recipe and verification path for distributing TornadoFX applications.

### Modified Capabilities

- `documentation-site`: navigation, bilingual pages, and README links for the starter, showcase, and packaging guides.

## Impact

- **New artifacts**: starter and showcase directories or modules, plus CI jobs that build and test them from a clean checkout.
- **Docs**: `README.md`, `docs/getting-started.{en,ru}.md`, new starter/packaging pages, `mkdocs.yml`, and `CHANGELOG.md`.
- **Build**: shared version properties for the starter; the published core artifact is unchanged apart from documentation.
- Out of scope: BOM publication, GraalVM native-image support, and installer signing/notarization.
