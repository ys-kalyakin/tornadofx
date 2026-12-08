# api-compatibility Specification

## Purpose
Guards the framework's public API against accidental binary and source incompatibilities, so consumers can upgrade within the same major version without recompiling or discovering removed members at runtime.

## Requirements

### Requirement: Release candidates are compared with the previous release
Every release candidate SHALL be compared against the latest published release of the same artifact before publication, and the comparison SHALL fail when the new artifact removes or changes a public API member in a binary-incompatible way.

#### Scenario: Accidental binary break fails
- **WHEN** a release candidate removes or changes the descriptor of a public method or class compared with the previous release
- **THEN** the compatibility check fails and the release is blocked

#### Scenario: Additive change passes
- **WHEN** a release candidate only adds public members or changes implementation without changing existing public descriptors
- **THEN** the compatibility check passes

### Requirement: Intentional breaks are explicit
A binary or source incompatibility SHALL be allowed only when the release is a new major version, the change is recorded in the changelog as breaking, and migration guidance is published.

#### Scenario: Major-version break is documented
- **WHEN** a major release intentionally removes a public API member
- **THEN** the compatibility check is configured to allow that specific change and the changelog and migration guide describe the removal

#### Scenario: Minor release cannot hide a break
- **WHEN** a minor or patch release contains an unapproved binary incompatibility
- **THEN** the check fails regardless of changelog text

### Requirement: Compatibility is checked on the published artifact
The check SHALL inspect the packaged jar's public API rather than source files, so Kotlin metadata, internal classes, and build-time-only changes do not affect the result.

#### Scenario: Jar is the comparison input
- **WHEN** the compatibility check runs during the release build
- **THEN** it compares the built jar with the previous published jar

#### Scenario: Internal changes do not fail
- **WHEN** a release changes private or internal implementation classes without changing public descriptors
- **THEN** the compatibility check passes
