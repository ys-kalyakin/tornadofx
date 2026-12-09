# Proposal

## Why

Coroutines are integrated only at the task boundary: `Task.await()`, suspend task bodies, and `ui { }`. Modern Kotlin applications use `Flow` and `StateFlow` for streams and expect background work to be tied to a component's lifecycle. Today consumers must assemble that scope and FX-thread dispatch themselves, which is easy to get wrong and leaks work after a view is undocked or closed.

## What Changes

- Add a lifecycle-bound `CoroutineScope` to `UIComponent`, cancelled automatically when the component is undocked or its window closes, so child coroutines cannot outlive the component.
- Add Flow bridges: collect a `Flow<T>` into an `ObservableList<T>`, expose a `StateFlow<T>` as a JavaFX property, and deliver collection/updates on the JavaFX application thread.
- Keep the existing opt-in kotlinx-coroutines contract: classic `runAsync`/`task` usage remains unchanged and loads no coroutine classes without the dependency.
- Provide a Flow-aware collection/launch helper where it removes boilerplate, with cancellation propagating in both directions.
- Document the lifecycle scope and Flow bridges in the async guide (EN/RU), and test cancellation, FX-thread delivery, and the absence of retained work after undock/close.

## Capabilities

### New Capabilities

- *(none — this extends the existing coroutine integration rather than introducing a separate capability)*

### Modified Capabilities

- `coroutines-async`: lifecycle-bound component scopes and Flow/StateFlow bridges extend the existing coroutine and async integration.

## Impact

- **Code**: `Coroutines.kt`, `Component.kt`/`UIComponent` lifecycle, and their tests.
- **Docs**: `docs/async.{en,ru}.md` and `CHANGELOG.md`.
- **Compatibility**: additive API only; `Task`, `runAsync`, `task`, and classic async behavior keep their signatures and semantics.
- Out of scope: async REST/WebSocket/SSE support (a separate change) and replacing the existing task machinery.
