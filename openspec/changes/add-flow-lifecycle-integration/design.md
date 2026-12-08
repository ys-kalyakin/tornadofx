# Design

## Context

See `proposal.md` — Why. Today `Coroutines.kt` bridges tasks to coroutines, and `Async.kt` keeps classic async usable without kotlinx-coroutines by checking for the classes at runtime. `UIComponent` already has lifecycle callbacks (`callOnDock`, `callOnUndock`) and a `close()` path, but no coroutine scope. The existing opt-in test loads the async API in a classloader that rejects `kotlinx.coroutines.*`, so the new API must not make that path load coroutine classes.

## Goals / Non-Goals

**Goals:**
- Give views and fragments a scope that dies with their UI lifecycle.
- Make the common Flow-to-FX property/list patterns one call.
- Preserve the existing opt-in dependency contract and classic async behavior.

**Non-Goals:**
- Replacing `Task`, `runAsync`, or the existing coroutine task bridge.
- A general-purpose DI or coroutine framework.
- Async REST/WebSocket/SSE; that is a separate change.

## Decisions

### 1. Put the new API in `Flow.kt`, not in `Coroutines.kt`

Create `Flow.kt` with the lifecycle scope extension and the Flow bridges. `Component.kt`/`Async.kt` must not reference `CoroutineScope` or `kotlinx.coroutines.flow.*` types. The only core change is a generic lifecycle hook on `UIComponent`: an internal list of `() -> Unit` actions run by `callOnUndock()`. This keeps the classic path free of coroutine class loading and lets the existing `AsyncWithoutCoroutinesTest` contract extend to components.

*Alternative considered:* add a `CoroutineScope` member to `UIComponent` directly — simpler, but it puts coroutine types in the core UI class and risks loading them for consumers who never use coroutines.

### 2. Lifecycle scope is a `SupervisorJob` on `Dispatchers.Default`

Expose `val UIComponent.lifecycleScope: CoroutineScope`. It uses `SupervisorJob() + Dispatchers.Default`, so one failed child does not cancel its siblings and blocking work is expected to switch to `Dispatchers.IO`. The scope is stored per component and registered with the undock hook; undocking or closing cancels it and removes the entry, and docking again creates a fresh scope. Access is synchronized because a scope may be requested from a background coroutine.

*Alternative considered:* use `Dispatchers.JavaFx` as the default — convenient for UI updates but would make background work block the FX thread, which is the opposite of the existing async design.

### 3. Flow bridge appends into an `ObservableList`

`Flow<T>.collectAsObservableList(scope, list = FXCollections.observableArrayList())` launches collection in the supplied scope, appends each emission to the list through the FX thread, and returns the list. It stops when the scope is cancelled. The bridge checks the scope before applying an update so a cancellation racing with an emission cannot append after undock. No separate `launchUI` helper is added: the existing suspend `ui { }` and the lifecycle scope cover the same need without another overload.

*Alternative considered:* replace the list contents per emission — ambiguous for a `Flow<T>` and surprising for streams; callers that emit whole collections can use `map { it.toList() }` with a future list-replacement variant.

### 4. StateFlow bridge mirrors into a read-only property

`StateFlow<T>.asProperty(scope)` returns a read-only JavaFX property initialized to the current value and updated on the FX thread. Collection stops with the scope. This is the minimal useful bridge for view models that already expose `StateFlow`.

### 5. Tests prove cancellation and thread affinity

Add tests for: undock cancels the scope and child cleanup runs; redock produces a fresh scope; Flow emissions arrive in order on the FX thread; cancellation stops further appends; StateFlow initial/update/cancellation; and a classloader test proves loading `UIComponent`/`Component` without kotlinx-coroutines does not load Flow or coroutine classes.

## Risks / Trade-offs

- **Default dispatcher choice** → document that blocking work must use `Dispatchers.IO`; the scope is not a replacement for the task worker pools.
- **Lifecycle races** → cancel on undock and check the scope before each FX update; tests cover cancellation during emission.
- **Property bridge is read-only** → deliberate; two-way binding to a MutableStateFlow is a larger API and is out of scope.
- **Appending semantics** → a Flow of snapshots grows the list; callers should emit deltas or map to a list-replacement API later if needed.
- **Weak references and cleanup** → scope entries are removed on undock; the classloader test guards the opt-in path.

## Migration Plan

Additive API only. Existing `Task`/`runAsync` code and classic `ui { }` chains are unchanged. Consumers who do not declare kotlinx-coroutines never load the new file. Documentation and CHANGELOG describe the new opt-in API.
