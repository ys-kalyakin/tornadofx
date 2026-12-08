# Tasks

## 1. Sample workspace

- [ ] 1.1 Create the `samples/` Gradle Kotlin DSL multi-project with a pinned wrapper and a `tornadofxVersion` property; verify `cd samples && ./gradlew projects` lists `starter`, `showcase`, and `packaging`
- [ ] 1.2 Configure Kotlin, OpenJFX, and `application` conventions for the sample subprojects; verify `./gradlew tasks` resolves without dependency or plugin errors

## 2. Starter

- [ ] 2.1 Implement the starter `App`, initial `View`, and launcher; verify the app starts and shows the View with `./gradlew :starter:run`
- [ ] 2.2 Add a TestFX headless test for the initial View and verify `./gradlew :starter:test` passes on a monitorless machine
- [ ] 2.3 Add `docs/starter.en.md` and `docs/starter.ru.md`, the navigation entry, and the README onboarding link; verify `python docs/check-parity.py` and `mkdocs build --strict` pass

## 3. Reference application

- [ ] 3.1 Implement the showcase screens for views/DI, type-safe builders/CSS, async, REST/serialization, Workspace/Wizard, and the custom controls; verify `./gradlew :showcase:build` succeeds
- [ ] 3.2 Add a smoke test that opens the showcase's initial screen and verify `./gradlew :showcase:test` passes headless
- [ ] 3.3 Add `docs/showcase.en.md` and `docs/showcase.ru.md` with the navigation entry; verify parity and the strict documentation build pass

## 4. Packaging

- [ ] 4.1 Create the modular `:packaging` application with `module-info.java` and a launcher; verify `./gradlew :packaging:build` succeeds
- [ ] 4.2 Add the `jlink` task and verify the produced runtime image starts and loads a stylesheet and i18n resource
- [ ] 4.3 Add the `jpackage` task and verify it produces a startable app image on Linux
- [ ] 4.4 Add `docs/packaging.en.md` and `docs/packaging.ru.md`, including Windows/macOS prerequisites and signing/notarization follow-ups; verify the documented commands match the Gradle tasks
- [ ] 4.5 Add a packaging smoke check that fails when a required module or resource is removed, and verify the failure is visible in CI

## 5. CI and integration

- [ ] 5.1 Add a `samples` CI job on Ubuntu, Windows, and macOS that installs the core snapshot and runs `./gradlew build`; verify all three matrix jobs pass
- [ ] 5.2 Add a packaging CI job on the OS matrix that builds and smoke-starts the app image; verify the job passes on each supported OS
- [ ] 5.3 Run the full verification: `./mvnw -B -Pheadless verify`, `cd samples && ./gradlew build`, the packaging smoke commands, and `mkdocs build --strict`
