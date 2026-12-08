# Design

## Context

See `proposal.md` — Why. The current build pins Kotlin 2.4.21 and JavaFX 21.0.13 (compile-scope, platform classifiers), compiles with a JDK 21 toolchain, and publishes Java 17 bytecode. The jar has no explicit JPMS identity, CI runs only on `ubuntu-latest` with JDK 21. Maven Central currently exposes 2.1.1 as the latest published release; 2.1.2 is tagged locally but not yet resolvable from Central, so the gate auto-detects 2.1.1 as its baseline. JavaFX 25 jars are Java 23 class files (major version 67), so JavaFX 25 requires JDK 23+ even though TornadoFX itself stays on Java 17 bytecode.

## Goals / Non-Goals

**Goals:**
- Give the artifact a stable module name without destabilizing existing classpath consumers.
- Verify the supported JDK/JavaFX combinations and document how consumers choose the JavaFX line.
- Block accidental public-API breaks in CI while keeping a documented path for major-version breaks.

**Non-Goals:**
- A full `module-info.java` descriptor, jlink images, or native packaging in this change.
- Raising the minimum supported JDK or JavaFX line.
- Publishing a BOM or changing JavaFX dependencies to `provided` scope.

## Decisions

### 1. Automatic module name now, full descriptor later

Add `Automatic-Module-Name: tornadofx` through `maven-jar-plugin` manifest entries. A full `module-info.java` is deferred because the framework mixes Kotlin and Java sources, uses reflection for DI/FXML, confines `com.sun.javafx` usage to framework namespaces, and must keep the classpath path unchanged. An automatic module name is enough for a stable `jar --describe-module` identity and modular compilation; jlink itself requires an explicit module descriptor, so the packaging change must add one (or a supported workaround) before it can promise a jlink image. The name stays the same if a full descriptor is added later.

*Alternative considered:* full `module-info` now — rejected because it would force module-path decisions on reflection, resources, and optional dependencies before the compatibility matrix is proven.

### 2. Keep the JavaFX 21 compile baseline; test JavaFX 25 on a compatible JDK

Keep compiling against JavaFX 21 and publishing Java 17 bytecode. JavaFX 25 requires JDK 23+, so the matrix is split rather than treating every JDK/JavaFX pair as valid:

- JDK 17 + JavaFX 21: full headless suite.
- JDK 21 + JavaFX 21: full headless suite (current default).
- JDK 25 + JavaFX 25: focused platform smoke test under Xvfb, plus build/package.
- Windows and macOS: build and package with JDK 21; UI tests stay on Linux.

Use the existing `javafx.version` Maven property for the override, and document the consumer-side equivalent. Do not change JavaFX dependencies to `provided` in this change: that would force every consumer to add JavaFX and is a separate compatibility decision.

*Alternative considered:* move the compile baseline to JavaFX 25 — rejected because it would raise the minimum JDK for all consumers and break the JDK 17 promise.

### 3. Use japicmp as the binary-compatibility gate

Add `japicmp-maven-plugin` 0.27.0 bound to `verify`. It compares the built jar with the latest published release below the current version (currently 2.1.1 for 2.1.3-SNAPSHOT; it will pick up 2.1.2 when Central publishes it), checks the packaged jar rather than sources, and fails on binary and source incompatibilities. Keep the default fail flags for minor/patch releases; a major-release profile may disable the break flags when the changelog and migration guide record the intentional break.

*Alternative considered:* Revapi — more configurable but heavier to tune for Kotlin-generated members; japicmp is sufficient for the public JVM surface.

### 4. CI matrix stays split by purpose

Keep the existing headless suite as the main test gate. Add a build/package matrix for Linux, Windows, and macOS with JDK 21, plus the runtime compatibility jobs above. Windows and macOS do not run UI tests in this change because the current Monocle setup is Linux-oriented; they verify compilation, packaging, and the manifest.

### 5. Documentation is part of the deliverable

Add a bilingual support-policy page with the tested combinations, the JavaFX override recipe, and the module-name/jlink note. Update README, migration guidance, and CHANGELOG so consumers can see which combinations are supported versus merely expected to work.

## Risks / Trade-offs

- **jlink cannot link automatic modules reliably** → keep jlink out of this change and make a full `module-info` (or a supported workaround) a prerequisite of the packaging change.
- **japicmp can flag Kotlin-generated members** → start with `onlyModified` and `ignoreMissingClasses`, run against 2.1.2, and add only justified exclusions.
- **JavaFX 25 requires JDK 23+, which conflicts with the Java 17 baseline** → document two distinct supported lines instead of claiming one universal matrix.
- **CI cost grows with OS/JDK jobs** → keep Windows/macOS to build/package and run the full suite only on Linux.
- **Transitive JavaFX 21 remains the default** → document the override; changing dependency scope is intentionally out of scope.

## Migration Plan

No source migration is required: adding a manifest entry is transparent to classpath consumers. The release notes and support-policy page state the tested combinations. If the manifest entry causes an unexpected issue, the rollback is to remove the `manifestEntries` configuration; no API or runtime behavior is otherwise changed.
