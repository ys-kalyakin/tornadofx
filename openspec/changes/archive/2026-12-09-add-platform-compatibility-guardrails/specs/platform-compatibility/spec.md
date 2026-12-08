# Spec Delta

## MODIFIED Requirements

### Requirement: Modern platform baseline
The framework SHALL build with a JDK 21 toolchain, compile against OpenJFX 21 as the minimum baseline, and publish bytecode that a JDK 17+ runtime can load. The framework SHALL be built with Kotlin 2.x. The supported JavaFX lines SHALL be 21 LTS and 25 LTS; JavaFX 25 requires a JDK that supports its class files and SHALL be tested on a compatible JDK.

#### Scenario: Build on JDK 21
- **WHEN** the project is built with a JDK 21 toolchain
- **THEN** the build succeeds and the produced jar contains Java 17 class files

#### Scenario: Consumer on the new stack
- **WHEN** an application runs on a JDK 17+ runtime with JavaFX 21 and the built TornadoFX artifact on its classpath
- **THEN** framework components (App, View, layouts) initialize and render without linking errors

#### Scenario: Consumer on the JavaFX 25 stack
- **WHEN** an application runs on a JDK 23+ runtime with JavaFX 25 and the built TornadoFX artifact on its classpath
- **THEN** framework components initialize and render without linking errors

## ADDED Requirements

### Requirement: CI verifies the supported platform matrix
CI SHALL verify the framework on Linux, Windows, and macOS, on JDK 17, 21, and 25, and against JavaFX 21 and 25 where the JDK supports that JavaFX line. The headless UI suite SHALL run on Linux, and every supported OS SHALL at least build and package the artifact.

#### Scenario: Linux headless suite passes
- **WHEN** CI runs the headless UI suite on Linux with a supported JDK and JavaFX combination
- **THEN** the suite passes

#### Scenario: Windows and macOS builds pass
- **WHEN** CI builds and packages the artifact on Windows and macOS
- **THEN** both builds succeed

#### Scenario: Runtime compatibility is exercised
- **WHEN** CI runs the compatibility jobs for JDK 17/21 with JavaFX 21 and for JDK 23+/25 with JavaFX 25
- **THEN** each supported combination starts a View without linking errors

### Requirement: Consumers can select the JavaFX line
The project SHALL document how an application selects JavaFX 21 or 25 independently of the framework's transitive dependency, and SHALL verify that overriding the JavaFX version does not require changing TornadoFX APIs.

#### Scenario: JavaFX 25 override is documented and tested
- **WHEN** a consumer follows the documented override to use JavaFX 25
- **THEN** the application builds and starts without downgrading JavaFX or changing TornadoFX code

#### Scenario: Default remains JavaFX 21
- **WHEN** a consumer declares TornadoFX without overriding JavaFX
- **THEN** the dependency resolves to the JavaFX 21 baseline
