# jpms-module Specification

## Purpose
Defines a stable JPMS identity for the published TornadoFX artifact so modular applications can consume it without relying on a filename-derived automatic module name.

## Requirements

### Requirement: Published artifact has a stable module name
The published jar SHALL declare an explicit JPMS module name that is stable across releases and independent of the artifact file name. The module name SHALL be `tornadofx`.

#### Scenario: Manifest exposes the module name
- **WHEN** the published jar's manifest is inspected
- **THEN** it contains an explicit `Automatic-Module-Name` entry with the value `tornadofx`, until a full module descriptor replaces it without changing the module name

#### Scenario: Module name is stable across releases
- **WHEN** two consecutive releases are inspected
- **THEN** both expose the same JPMS module name

### Requirement: Module-path consumption works
A modular application SHALL be able to place the framework artifact on the module path, declare a dependency on `tornadofx`, and start a View without split-package or readability errors.

#### Scenario: Modular application starts
- **WHEN** a minimal modular application declares a dependency on the framework and shows a View
- **THEN** the application starts and renders the View without JPMS errors

#### Scenario: Classpath consumption remains supported
- **WHEN** a non-modular application uses the artifact on the classpath
- **THEN** it starts and renders a View as before
