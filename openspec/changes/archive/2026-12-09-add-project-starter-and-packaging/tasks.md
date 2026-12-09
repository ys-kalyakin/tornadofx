# Tasks

## 1. Sample workspace

- [x] 1.1 Create the `samples/` Gradle Kotlin DSL multi-project with a pinned wrapper and a `tornadofxVersion` property; verify `cd samples && ./gradlew projects` lists `starter`, `showcase`, and `packaging`
- [x] 1.2 Configure Kotlin, OpenJFX, and `application` conventions for the sample subprojects; verify `./gradlew tasks` resolves without dependency or plugin errors

## 2. Starter

- [x] 2.1 Implement the starter `App`, initial `View`, and launcher; verify the app starts and shows the View with `./gradlew :starter:run`
- [x] 2.2 Add a TestFX headless test for the initial View and verify `./gradlew :starter:test` passes on a monitorless machine
- [x] 2.3 Add `docs/starter.en.md` and `docs/starter.ru.md`, the navigation entry, and the README onboarding link; verify `python docs/check-parity.py` and `mkdocs build --strict` pass

## 3. Reference application

- [x] 3.1 Implement the showcase screens for views/DI, type-safe builders/CSS, async, REST/serialization, Workspace/Wizard, and the custom controls; verify `./gradlew :showcase:build` succeeds
- [x] 3.2 Add a smoke test that opens the showcase's initial screen and verify `./gradlew :showcase:test` passes headless
- [x] 3.3 Add `docs/showcase.en.md` and `docs/showcase.ru.md` with the navigation entry; verify parity and the strict documentation build pass

## 4. Packaging

- [x] 4.1 Create the modular `:packaging` application with `module-info.java` and a launcher; verify `./gradlew :packaging:build` succeeds
- [x] 4.2 Add the `jlink` task and verify the produced runtime image starts and loads a stylesheet and i18n resource
- [x] 4.3 Add the `jpackage` task and verify it produces a startable app image on Linux
- [x] 4.4 Add `docs/packaging.en.md` and `docs/packaging.ru.md`, including Windows/macOS prerequisites and signing/notarization follow-ups; verify the documented commands match the Gradle tasks
- [x] 4.5 Add a packaging smoke check that fails when a required module or resource is removed, and verify the failure is visible in CI

## 5. CI and integration

- [x] 5.1 Add a `samples` CI job on Ubuntu, Windows, and macOS that installs the core snapshot and runs `./gradlew build`; verify all three matrix jobs pass
- [x] 5.2 Add a packaging CI job on the OS matrix that builds and smoke-starts the app image; verify the job passes on each supported OS
- [x] 5.3 Run the full verification: `./mvnw -B -Pheadless verify`, `cd samples && ./gradlew build`, the packaging smoke commands, and `mkdocs build --strict`
