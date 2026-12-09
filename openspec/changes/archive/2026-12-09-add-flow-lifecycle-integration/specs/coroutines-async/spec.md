# Spec Delta

## ADDED Requirements

### Requirement: UI components expose a lifecycle-bound coroutine scope
The framework SHALL provide a `CoroutineScope` bound to a `UIComponent`'s lifecycle. The scope SHALL be cancelled when the component is undocked or its window closes, cancelling all child coroutines; a later dock SHALL provide a fresh, active scope.

#### Scenario: Undock cancels child coroutines
- **WHEN** a coroutine launched through the component's lifecycle scope is running and the component is undocked
- **THEN** the coroutine is cancelled and its cancellation cleanup runs

#### Scenario: Window close cancels child coroutines
- **WHEN** a component's window closes while a lifecycle-scoped coroutine is running
- **THEN** the coroutine is cancelled and no further work from it runs

#### Scenario: Redock provides a fresh scope
- **WHEN** a component is undocked and then docked again
- **THEN** its lifecycle scope is active again and newly launched work runs

### Requirement: Flows can feed JavaFX observable collections
The framework SHALL provide a Flow collector that appends each emitted item to an `ObservableList` on the JavaFX application thread and stops collecting when the owning scope is cancelled.

#### Scenario: Emissions update the list in order
- **WHEN** a Flow emits items while its owning component is active
- **THEN** each item appears in the observable list in emission order, and list change notifications fire on the JavaFX application thread

#### Scenario: Cancellation stops collection
- **WHEN** the owning scope is cancelled while the Flow is still emitting
- **THEN** no further items are appended to the list

#### Scenario: Collection does not block the caller
- **WHEN** a Flow is collected through the bridge
- **THEN** collection runs asynchronously in the supplied scope rather than blocking the calling thread

### Requirement: StateFlow can back a JavaFX property
The framework SHALL expose a `StateFlow` as a read-only JavaFX property whose value follows the state flow and is updated on the JavaFX application thread.

#### Scenario: Initial state is visible immediately
- **WHEN** a StateFlow is exposed as a property
- **THEN** the property initially holds the StateFlow's current value

#### Scenario: State changes update the property
- **WHEN** the StateFlow emits a new value while the owning scope is active
- **THEN** the property holds the new value and its change notification fires on the JavaFX application thread

#### Scenario: Cancellation stops updates
- **WHEN** the owning scope is cancelled
- **THEN** later StateFlow emissions no longer update the property

### Requirement: Flow and lifecycle APIs remain opt-in
The Flow and lifecycle APIs SHALL be shipped in the core artifact without making kotlinx-coroutines a required runtime dependency: classic async and component usage SHALL work without kotlinx-coroutines on the classpath, and consumers using the new APIs declare kotlinx-coroutines themselves.

#### Scenario: Classic usage without coroutines still works
- **WHEN** a consumer uses only classic async and UI component APIs without declaring kotlinx-coroutines
- **THEN** no coroutine class is loaded and the behavior is unchanged

#### Scenario: Flow usage works with the consumer's coroutines version
- **WHEN** a consumer declares kotlinx-coroutines and uses the lifecycle scope or Flow bridges
- **THEN** the APIs work against the coroutines version the consumer provides
