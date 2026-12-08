# Tasks

## 1. JPMS module identity

- [x] 1.1 Add `Automatic-Module-Name: tornadofx` to the `maven-jar-plugin` manifest entries and verify with `./mvnw -B -DskipTests package` plus `jar --describe-module --file target/tornadofx-*.jar`
- [x] 1.2 Add a minimal modular smoke fixture that requires `tornadofx`, shows a JavaFX `View`, and exits; verify it starts with `java --module-path` and the built jar
- [x] 1.3 Document the module name and classpath/module-path behavior in the support-policy page and verify the documented commands work

## 2. Binary compatibility gate

- [x] 2.1 Add `japicmp-maven-plugin` bound to `verify`, comparing the built jar with the latest published release and failing on binary/source incompatibilities; verify `./mvnw -B -DskipTests verify` passes against the current baseline (2.1.1; 2.1.2 is tagged but not yet on Central)
- [x] 2.2 Add the major-release escape hatch (a documented property/profile that disables the break flags only for an intentional major release) and verify the default build still fails on an artificial signature break
- [x] 2.3 Add the compatibility policy to the support-policy page and CHANGELOG, and verify the documented release command runs the gate

## 3. Platform compatibility matrix

- [x] 3.1 Add a focused platform smoke test that starts the JavaFX toolkit, renders a `View`, and exits; verify it passes under the existing headless profile
- [x] 3.2 Extend `.github/workflows/ci.yml` with Linux/Windows/macOS build-and-package jobs on JDK 21; verify each job resolves dependencies and produces the jar
- [x] 3.3 Add Linux runtime jobs for JDK 17 + JavaFX 21, JDK 21 + JavaFX 21, and JDK 25 + JavaFX 25; run the full headless suite on the JavaFX 21 jobs and the smoke test under Xvfb on JavaFX 25
- [x] 3.4 Add a manifest/module-name check to CI and verify the job fails if `Automatic-Module-Name` is missing

## 4. Documentation and support policy

- [x] 4.1 Add bilingual `docs/support-policy.en.md` and `docs/support-policy.ru.md` covering the supported JDK/JavaFX matrix, the JavaFX override recipe, JPMS/jlink notes, and the compatibility policy
- [x] 4.2 Add the support-policy page to `mkdocs.yml`, link it from the README, and verify `python docs/check-parity.py` and `mkdocs build --strict` pass
- [x] 4.3 Update `CHANGELOG.md` and the migration pages with the JavaFX 25 and compatibility-gate guidance, and verify every documented command matches the build

## 5. Integration verification

- [x] 5.1 Run `./mvnw -B -Pheadless verify` and confirm the headless suite, japicmp gate, and packaging all pass
- [x] 5.2 Run the modular smoke fixture against the packaged jar and confirm `jar --describe-module` reports `tornadofx`
- [x] 5.3 Build the documentation site in strict mode and confirm the new support-policy pages exist in both languages
