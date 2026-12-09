# Async

Long-running work must not run on the JavaFX Application Thread. TornadoFX
gives you small helpers that keep the UI responsive and move results back to
the UI thread automatically.

## runAsync / ui

`runAsync` executes a block on a background thread; `ui` receives its result
on the UI thread:

```kotlin
runAsync {
    controller.loadCustomers()          // background
} ui {
    customerTable.items = it            // UI thread
}
```

`runLater` schedules a block on the UI thread (optionally after a delay):

```kotlin
runLater(1.seconds) {
    statusLabel.text = "Done"
}
```

## Progress

Bind a `TaskStatus` to a progress indicator and pass it to `runAsync`:

```kotlin
class MyView : View() {
    val status = TaskStatus()

    override val root = vbox {
        progressbar(status.progress)
    }

    init {
        runAsync(status) {
            downloadAll()
        } ui {
            updateList(it)
        }
    }
}
```

## asyncItems

`asyncItems` loads items into a list-backed control on a background thread
and assigns the result on the UI thread — a common alternative to the explicit
`runAsync/ui` pair:

```kotlin
customerTable.asyncItems { controller.loadCustomers() }
```

## Cancellation and completion

Async tasks return a `Task`; chain completion with `success`/`fail`:

```kotlin
runAsync { heavyComputation() }
    .success { showResult(it) }
    .fail { showError(it) }
```

The framework shuts its worker thread pools down when the application stops,
so you do not need to manage executor lifecycles in normal applications. Use
`beforeShutdown { }` for your own shutdown cleanup.

## Coroutines

Task bodies are suspend functions, so the async machinery integrates with
`kotlinx.coroutines` directly. The coroutine support is opt-in: TornadoFX
compiles against `kotlinx-coroutines-core` and `kotlinx-coroutines-javafx`
as `provided` dependencies and never pulls them transitively — declare them
yourself when you use the coroutine API:

```xml
<dependency>
    <groupId>org.jetbrains.kotlinx</groupId>
    <artifactId>kotlinx-coroutines-core</artifactId>
    <version>1.10.2</version>
</dependency>
<dependency>
    <groupId>org.jetbrains.kotlinx</groupId>
    <artifactId>kotlinx-coroutines-javafx</artifactId>
    <version>1.10.2</version>
</dependency>
```

Classic `runAsync { } ui { }` chains keep working without these dependencies
on the classpath.

### Suspend task bodies

`runAsync` and `task` bodies may suspend: call other suspend functions, hop
to the UI thread with `ui { }` (a suspend member of the task), and report
progress with `updateProgress`/`updateMessage`:

```kotlin
runAsync(status) {
    updateMessage("Loading customers...")
    val customers = api.fetchCustomers()          // suspend call
    ui { customerTable.items = customers.asObservable() }
    customers                                     // becomes the task value
} ui {
    statusLabel.text = "Loaded ${it.size} customers"
}
```

Inside a suspend body, `ui { }` dispatches the block onto the JavaFX
Application Thread immediately and resumes the body with the block's result;
it runs inline, without a thread hop, when called from the UI thread itself.
Note the difference from the `... ui { }` chain: the chain attaches a success
callback to the task, while the suspend `ui { }` hops right now.

### Awaiting tasks

Any TornadoFX task — and any JavaFX `Task`/`Service` worker — can be awaited
from a coroutine without blocking a thread. The task's failure is rethrown at
the await site, and a cancelled task resumes the awaiting coroutine with a
`CancellationException`:

```kotlin
scope.launch {
    val customers = downloadTask.await()
    withContext(Dispatchers.JavaFx) { customerTable.items = customers }
}
```

### Cancellation mapping

Cancellation works in both directions:

- Cancelling the task cancels the running body: it stops at its next
  suspension point and the task reports the cancelled state.
- Cancelling the coroutine that awaits a running task cancels that task, so
  no background work survives the awaiting coroutine.
- A `CancellationException` escaping the body is treated as cancellation, not
  failure: the task lands in the cancelled state.

```kotlin
val download = runAsync(status) {
    updateMessage("Downloading...")
    api.download().await()
} ui { showResult(it) }

// From anywhere, later:
download.cancel()   // the body stops at its next suspension point
```

## Lifecycle-bound component scope

Every `UIComponent` exposes `lifecycleScope`, a `CoroutineScope` tied to the
component's UI lifecycle. The scope uses a `SupervisorJob` and
`Dispatchers.Default`; launch background work from it instead of creating a
detached scope:

```kotlin
class CustomerView : View() {
    private val controller: CustomerController by inject()
    private val customers = FXCollections.observableArrayList<Customer>()

    override val root = tableview(customers) {
        column("Name", Customer::name)
    }

    init {
        controller.customerFlow.collectAsObservableList(lifecycleScope, customers)
    }
}
```

The scope is cancelled when the component is undocked, its window closes, or
it is uninitialized. All child coroutines are cancelled with it, so you do not
need to track and cancel them manually. Docking the component again creates a
fresh scope; a reference to the old, cancelled scope stays cancelled.

The default dispatcher is `Dispatchers.Default`, which is suitable for CPU
work. Switch to `Dispatchers.IO` for blocking calls:

```kotlin
lifecycleScope.launch {
    val customers = withContext(Dispatchers.IO) { api.loadCustomersBlocking() }
    customerTable.items = customers.asObservable()
}
```

A manually cancelled scope also stops the Flow bridges below. If you cancel
and then need a new scope while the component is still docked, access
`lifecycleScope` again after the cancellation.

## Flow and StateFlow bridges

`collectAsObservableList` collects a `Flow` in the supplied scope and appends
each item to a JavaFX `ObservableList` on the FX application thread. The list
is returned immediately; collection runs asynchronously:

```kotlin
val customers = FXCollections.observableArrayList<Customer>()
controller.customerFlow.collectAsObservableList(lifecycleScope, customers)
```

Each emission appends one item. If you have a Flow of complete snapshots,
map it first, or use a list-replacement helper in your own code. Cancelling the
scope stops collection; an emission that is already in flight is checked
before it touches the list.

`asProperty` exposes a `StateFlow` as a read-only JavaFX property. The property
starts with the StateFlow's current value and follows later updates on the FX
thread:

```kotlin
class StatusView : View() {
    private val controller: StatusController by inject()
    private val status = controller.status.asProperty(lifecycleScope)

    override val root = vbox {
        label(status)
    }
}
```

The property is read-only by design; use a `MutableStateFlow` in the view
model and send changes through it. Both bridges are part of the opt-in
coroutine API: consumers that only use classic `runAsync`/`task` still do not
need kotlinx-coroutines on the runtime classpath.
