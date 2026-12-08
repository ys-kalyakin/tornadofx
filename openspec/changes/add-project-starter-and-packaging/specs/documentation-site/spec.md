# Spec Delta

## ADDED Requirements

### Requirement: Starter and packaging guides are published bilingually
The documentation site SHALL include pages for the starter, the reference application, and application packaging in English and Russian, and SHALL expose them in the site navigation.

#### Scenario: Guides exist in both languages
- **WHEN** the documentation site is built
- **THEN** English and Russian pages exist for the starter, reference application, and packaging guides

#### Scenario: Navigation exposes the guides
- **WHEN** a visitor opens the site navigation
- **THEN** entries for Getting started with the starter, the reference application, and Packaging resolve to published pages

### Requirement: README points to the maintained onboarding path
The project README SHALL link to the starter and packaging guides and SHALL NOT present the old upstream Maven archetype as the recommended way to start a TornadoFX project.

#### Scenario: README onboarding links are current
- **WHEN** a reader follows the README's getting-started links
- **THEN** they reach the maintained starter or packaging guide rather than the retired upstream archetype

#### Scenario: Packaging guidance is discoverable
- **WHEN** a reader looks for a way to distribute a TornadoFX application
- **THEN** the README or getting-started page links to the packaging guide
