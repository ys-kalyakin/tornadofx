# project-starter Specification

## Purpose
Provides a runnable, CI-verified starting point for new TornadoFX applications, plus a reference application that demonstrates the framework's current API instead of leaving users to assemble a project from tests and old upstream examples.

## Requirements

### Requirement: Starter builds and runs from a clean checkout
The project SHALL provide a starter application using the current TornadoFX coordinates and the supported JDK, JavaFX, and Kotlin versions. A clean checkout SHALL build without manual setup and SHALL start an application window with a View.

#### Scenario: Clean checkout builds
- **WHEN** the starter is built from a clean checkout with the documented toolchain
- **THEN** dependency resolution and compilation succeed without editing build files

#### Scenario: Starter application starts
- **WHEN** the starter application is launched
- **THEN** it shows its initial View and exits cleanly when the window is closed

### Requirement: Starter includes a headless UI test
The starter SHALL include a TestFX-based UI test that exercises the initial View and SHALL pass in headless mode on a monitorless machine.

#### Scenario: Headless test passes
- **WHEN** the starter's test task runs with the documented headless settings on a machine without a display
- **THEN** the UI test passes

### Requirement: Reference application exercises the core framework
The project SHALL provide a reference application that compiles and is tested in CI, and that demonstrates Views and dependency injection, type-safe builders and CSS, async execution, REST and serialization, Workspace/Wizard, and the custom controls using the current public API.

#### Scenario: Reference application builds
- **WHEN** CI builds the reference application from a clean checkout
- **THEN** compilation and its tests succeed

#### Scenario: Examples use the current API
- **WHEN** a reader copies a reference example into their own project built on the current artifact
- **THEN** the example compiles without removed HttpClient 4, OSGi, or Java 8 APIs

### Requirement: Starter stays aligned with the current artifact
The starter and reference application SHALL use the current TornadoFX coordinates and a version that CI overrides to the build under test, and SHALL NOT reference the retired `no.tornado` coordinates.

#### Scenario: Current coordinates are used
- **WHEN** the starter's build files are inspected
- **THEN** they reference `io.github.ys-kalyakin:tornadofx` and no retired coordinates

#### Scenario: CI tests the local artifact
- **WHEN** CI builds the starter against the current project version
- **THEN** the override resolves the local snapshot and the build succeeds
