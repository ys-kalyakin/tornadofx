package tornadofx

import javafx.beans.property.ReadOnlyObjectProperty
import javafx.beans.property.ReadOnlyObjectWrapper
import javafx.collections.FXCollections
import javafx.collections.ObservableList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.WeakHashMap

private val lifecycleScopes = WeakHashMap<UIComponent, CoroutineScope>()
private val lifecycleScopesLock = Any()

/**
 * A coroutine scope tied to this component's UI lifecycle.
 *
 * The scope is created on first access and cancelled when the component is
 * undocked, its window closes, or it is uninitialized. Docking again creates a
 * fresh scope. The default dispatcher is [Dispatchers.Default]; blocking work
 * should switch to [Dispatchers.IO].
 */
val UIComponent.lifecycleScope: CoroutineScope
    get() = synchronized(lifecycleScopesLock) {
        val existing = lifecycleScopes[this]
        if (existing != null && existing.isActive) {
            existing
        } else {
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
            lifecycleScopes[this] = scope
            addUndockAction {
                scope.cancel()
                synchronized(lifecycleScopesLock) {
                    if (lifecycleScopes[this] === scope) lifecycleScopes.remove(this)
                }
            }
            scope
        }
    }

/**
 * Collect this flow into [list] on the FX application thread.
 *
 * Collection runs asynchronously in [scope] and stops when the scope is
 * cancelled. The list is returned immediately.
 */
fun <T> Flow<T>.collectAsObservableList(
        scope: CoroutineScope,
        list: ObservableList<T> = FXCollections.observableArrayList()
): ObservableList<T> {
    scope.launch {
        collect { item ->
            scope.coroutineContext.ensureActive()
            withFxThread {
                if (scope.isActive) list.add(item)
            }
        }
    }
    return list
}

/**
 * Expose this state flow as a read-only JavaFX property updated on the FX
 * application thread. Collection stops when [scope] is cancelled.
 */
fun <T> StateFlow<T>.asProperty(scope: CoroutineScope): ReadOnlyObjectProperty<T> {
    val property = ReadOnlyObjectWrapper(value)
    scope.launch {
        collect { newValue ->
            scope.coroutineContext.ensureActive()
            withFxThread {
                if (scope.isActive) property.value = newValue
            }
        }
    }
    return property.readOnlyProperty
}
