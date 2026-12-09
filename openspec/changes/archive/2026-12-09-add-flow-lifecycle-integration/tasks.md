# Tasks

## 1. Lifecycle hook and component scope

- [x] 1.1 Add an internal undock-action hook to `UIComponent` and run/clear it from `callOnUndock()`; verify existing docking and window-lifecycle tests still pass with `./mvnw -B -Pheadless test`
- [x] 1.2 Add `Flow.kt` with `UIComponent.lifecycleScope` (fresh `SupervisorJob` per dock, cancelled on undock/close) and verify a running child is cancelled on undock and a fresh scope is active after redock
- [x] 1.3 Verify closing a window cancels the lifecycle scope and that no child work runs after the close

## 2. Flow bridges

- [x] 2.1 Implement `Flow<T>.collectAsObservableList(scope, list)` with FX-thread appends and cancellation checks; verify emissions arrive in order on the FX thread and cancellation stops appends
- [x] 2.2 Implement `StateFlow<T>.asProperty(scope)` as a read-only property; verify the initial value, updates on the FX thread, and no updates after cancellation
- [x] 2.3 Verify a cancelled scope does not update the list or property even when an emission is in flight

## 3. Opt-in dependency contract

- [x] 3.1 Add a classloader-based test that loads `UIComponent`/`Component` while rejecting `kotlinx.coroutines.*`; verify no coroutine or Flow class is loaded and classic component usage still works
- [x] 3.2 Re-run the existing `AsyncWithoutCoroutinesTest` and verify classic async remains green without kotlinx-coroutines

## 4. Documentation

- [x] 4.1 Update `docs/async.en.md` and `docs/async.ru.md` with the lifecycle scope, Flow list bridge, StateFlow property bridge, dispatcher guidance, and cancellation semantics
- [x] 4.2 Add the new API to `CHANGELOG.md` and verify every documented example compiles against the current artifact
- [x] 4.3 Verify `python docs/check-parity.py` and `mkdocs build --strict` pass with the updated async pages

## 5. Integration verification

- [x] 5.1 Run `./mvnw -B -Pheadless verify` and confirm the full suite, including the new coroutine tests, passes
- [x] 5.2 Run the Flow/lifecycle tests under the headless profile and confirm no test leaks a live scope after undock or close
