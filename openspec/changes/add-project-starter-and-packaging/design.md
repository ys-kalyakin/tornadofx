# Design

## Context

See `proposal.md` — Why. The repository is a single Maven module, so the published artifact and its release pipeline must stay untouched. The README still points at the upstream Maven archetype with retired `no.tornado` coordinates, and there is no jlink/jpackage path. The documentation site is bilingual and has a strict page-parity check, so every new guide needs an English and a Russian page plus a navigation entry.

## Goals / Non-Goals

**Goals:**
- Make a new TornadoFX project runnable from a clean checkout with one documented command.
- Keep a reference application that exercises the framework and stays compiling in CI.
- Prove a packaging path on every OS the project supports, without adding a third-party packaging plugin.

**Non-Goals:**
- Publishing the starter or showcase to Maven Central.
- A BOM, GraalVM native-image support, or installer signing/notarization.
- Replacing the existing Maven build with Gradle.

## Decisions

### 1. Samples live in a Gradle multi-project under `samples/`

Add `samples/settings.gradle.kts`, a pinned Gradle wrapper, and three subprojects:

- `:starter` — non-modular, copyable Gradle Kotlin DSL application with a minimal View and a headless TestFX test.
- `:showcase` — non-modular reference application covering views/DI, builders/CSS, async, REST/serialization, Workspace/Wizard, and controls.
- `:packaging` — minimal modular application used by the jlink/jpackage recipe, so package complexity does not leak into the starter.

The published Maven build remains a single module. CI runs the core `./mvnw install` first, then builds the samples against the local snapshot. The starter's `tornadofxVersion` property defaults to the latest release for users and is overridden in CI with `-PtornadofxVersion=<project.version>`.

*Alternatives considered:* separate starter repository (drifts); Maven samples (weaker onboarding path and duplicates the build); a single giant sample (harder to copy as a starter).

### 2. Use the OpenJFX Gradle plugin and standard `application` plugin

Declare JavaFX through the OpenJFX Gradle plugin so platform classifiers are resolved consistently, and use the standard `application` plugin for `run`/`installDist`. No packaging plugin is introduced.

### 3. jlink/jpackage are plain Gradle `Exec` tasks on the modular sample

`:packaging` has a `module-info.java`, a `jlink` task that builds a runtime image with the required JavaFX modules, and a `jpackage` task that produces an app image from that runtime. CI runs `jlink` and `jpackage --type app-image` on Linux, Windows, and macOS; native installers and signing/notarization remain documented follow-ups. The recipe includes the framework, Kotlin runtime, JavaFX modules, CSS/FXML/i18n resources, and the launcher.

*Alternative considered:* `org.beryx.jlink` — convenient but adds a third-party plugin and hides the JDK commands the guide is supposed to teach.

### 4. Documentation is part of the sample build contract

Add `docs/starter.{en,ru}.md`, `docs/showcase.{en,ru}.md`, and `docs/packaging.{en,ru}.md`; update `mkdocs.yml` and the README. The docs commands are the same commands CI runs, and `python docs/check-parity.py` plus `mkdocs build --strict` gate the pages.

### 5. CI verifies samples and packaging on the OS matrix

Add a `samples` job with `os: [ubuntu-latest, windows-latest, macos-latest]`: install the core snapshot, then `./gradlew build` in `samples/`. Add a packaging job that runs `./gradlew :packaging:jlink :packaging:jpackage` and a short smoke start of the produced app image. UI tests stay headless on Linux; Windows/macOS verify compilation and packaging.

## Risks / Trade-offs

- **Two build systems in one repository** → keep the samples independent, pin the wrapper, and never publish their artifacts; CI makes drift visible.
- **Gradle wrapper adds binary files** → commit the standard wrapper once and pin the distribution URL/checksum.
- **jpackage output is platform-specific** → verify app-images on each OS, document signing/notarization as a follow-up, and do not claim reproducible installers yet.
- **Sample app can rot as the API evolves** → build and test every sample in CI on every change.
- **Starter version drift** → CI overrides the version from the root project; the docs explain how to pin a released version.

## Migration Plan

No migration for existing consumers. New users follow the starter; existing projects can copy the packaging tasks and module descriptor. If the samples cause CI instability, the core release workflow is unaffected because samples are separate jobs.
