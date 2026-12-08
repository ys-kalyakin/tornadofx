# Proposal

## Why

The fork presents itself as the modern TornadoFX line, but its platform guarantees stop at the versions it was built against: JavaFX 21 is the only tested line, the published jar has no explicit JPMS module identity, and CI runs only on Linux with JDK 21. Consumers on JavaFX 25 LTS or in modular/jlink applications have to discover compatibility by trial, and a minor release can silently change public JVM signatures — as 2.1.0 did with `runAsync`/`task`. That makes the framework harder to adopt and riskier to upgrade.

## What Changes

- Declare a stable JPMS module identity for the published jar: add `Automatic-Module-Name` now, and adopt a full `module-info` only if it does not compromise the supported stack. Document classpath and module-path usage; jlink packaging stays with the later packaging change because it requires a full module descriptor.
- Extend the platform baseline with a tested compatibility matrix: keep the JavaFX 21 LTS compile baseline and Java 17 bytecode, and verify each supported JDK/JavaFX combination — including JavaFX 21 on JDK 17/21 and JavaFX 25 LTS on its minimum supported JDK and on JDK 25.
- Clarify dependency override behavior: document how consumers select a different JavaFX line, so the transitive JavaFX 21 dependency does not surprise applications already on JavaFX 25.
- Expand CI beyond Linux/JDK 21: build and package on Linux, Windows, and macOS; run the headless UI suite on Linux; verify the built artifact on the supported JDK runtimes and JavaFX lines.
- Add an automated public-API compatibility gate (japicmp or revapi) comparing each release candidate with the latest published release. Unintentional binary breaks fail the build; intentional breaks require a major version and a changelog entry.
- Document the support policy: supported versus tested JDK/JavaFX/Kotlin combinations, module-path expectations, and the deprecation/removal process.

## Capabilities

### New Capabilities

- `jpms-module`: stable JPMS identity of the published artifact, and module-path and classpath behavior.
- `api-compatibility`: public API binary/source compatibility checks and the deprecation/removal policy for releases.

### Modified Capabilities

- `platform-compatibility`: supported JavaFX/JDK range, compatibility matrix, and dependency-override guidance replace the single JavaFX 21 baseline.

## Impact

- **Build**: `pom.xml` manifest/module metadata, JavaFX profiles, compatibility plugin, support-policy docs.
- **CI**: `.github/workflows/ci.yml` gains an OS/JDK/JavaFX matrix; the release workflow runs the compatibility gate.
- **Docs**: `README.md`, `docs/getting-started.{en,ru}.md`, `docs/migration.{en,ru}.md`, a support-policy page, and `CHANGELOG.md`.
- No source-level API changes are planned; the compatibility gate may surface existing breaks that must be fixed or documented.
- Out of scope: starter and jlink/jpackage recipes (wave 2), Flow/lifecycle integration (wave 3), and raising the minimum supported JDK or JavaFX baseline.
