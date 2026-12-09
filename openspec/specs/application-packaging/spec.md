# application-packaging Specification

## Purpose
Defines a supported, documented path for turning a TornadoFX application into a self-contained runtime image or native installer, so consumers do not have to invent jlink and jpackage setups for every release.

## Requirements

### Requirement: jlink runtime image is buildable
The project SHALL document and verify a jlink recipe that builds a runtime image from a TornadoFX application and includes the framework, OpenJFX, Kotlin runtime, and application resources.

#### Scenario: Runtime image builds
- **WHEN** the documented jlink command runs for the starter or reference application from a clean checkout
- **THEN** the command produces a runtime image without missing-module errors

#### Scenario: Image starts without an external JDK
- **WHEN** the produced image is launched on a machine without the build JDK or a separate JavaFX installation
- **THEN** the application starts and shows its initial View

#### Scenario: Resources load from the image
- **WHEN** the application in the image applies its type-safe stylesheet and loads an i18n message
- **THEN** both resources resolve without classloader errors

### Requirement: jpackage application image is buildable
The project SHALL document and verify a jpackage recipe that produces an application image or native installer for the platform where it runs, and SHALL document the platform-specific requirements for Windows and macOS.

#### Scenario: Application image is produced
- **WHEN** the documented jpackage command runs for the starter or reference application
- **THEN** it produces an application image that starts and shows the initial View

#### Scenario: Platform requirements are documented
- **WHEN** a maintainer reads the packaging guide for Windows or macOS
- **THEN** the guide lists the required JDK tools, signing/notarization prerequisites, and the command to produce the installer

### Requirement: Packaging is verified in CI
CI SHALL build and smoke-test at least one packaged artifact from a clean checkout, and SHALL fail when the documented packaging path breaks.

#### Scenario: Packaging smoke test passes
- **WHEN** CI runs the packaging smoke job on its supported platform
- **THEN** the packaged application image builds and starts

#### Scenario: Broken packaging fails CI
- **WHEN** a change removes a required module, resource, or launcher configuration
- **THEN** the packaging smoke job fails

### Requirement: Packaging uses the supported application layout
The packaging recipes SHALL use the framework's supported module-path or classpath layout and SHALL include the resources required by JavaFX controls, FXML, stylesheets, and i18n.

#### Scenario: FXML and CSS load in the package
- **WHEN** the packaged application loads an FXML view and a type-safe stylesheet
- **THEN** both load without missing-resource errors
