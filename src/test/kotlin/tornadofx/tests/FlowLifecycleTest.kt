package tornadofx.tests

import javafx.application.Platform
import javafx.collections.FXCollections
import javafx.collections.ListChangeListener
import javafx.scene.Scene
import javafx.scene.layout.Pane
import javafx.stage.Stage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.isActive
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.testfx.api.FxToolkit
import tornadofx.*
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotSame
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@Timeout(30)
class FlowLifecycleTest {
    private val primaryStage: Stage = FxToolkit.registerPrimaryStage()

    @AfterEach
    fun cleanup() {
        FxToolkit.cleanupStages()
    }

    @Test
    fun `undock cancels lifecycle scope and redock creates a fresh scope`() {
        val view = object : View("Lifecycle scope") {
            override val root = Pane()
        }

        view.callOnDock()
        val first = view.lifecycleScope
        val started = CountDownLatch(1)
        val cancelled = CountDownLatch(1)
        first.launch {
            started.countDown()
            try {
                delay(60_000)
            } finally {
                cancelled.countDown()
            }
        }

        assertTrue(started.await(5, TimeUnit.SECONDS))
        view.callOnUndock()
        assertTrue(cancelled.await(5, TimeUnit.SECONDS), "the child coroutine must be cancelled on undock")
        assertFalse(first.isActive)

        view.callOnDock()
        val second = view.lifecycleScope
        assertNotSame(first, second, "redock must create a fresh scope")
        assertTrue(second.isActive)

        second.cancel()
        view.unInit()
    }

    @Test
    fun `closing a window cancels the lifecycle scope`() {
        val view = object : View("Closing scope") {
            override val root = Pane()
        }
        view.init()

        FxToolkit.setupFixture {
            primaryStage.scene = Scene(view.root)
            primaryStage.show()
        }
        view.callOnDock()

        val scope = view.lifecycleScope
        val started = CountDownLatch(1)
        val cancelled = CountDownLatch(1)
        scope.launch {
            started.countDown()
            try {
                delay(60_000)
            } finally {
                cancelled.countDown()
            }
        }

        assertTrue(started.await(5, TimeUnit.SECONDS))
        FX.runAndWait { primaryStage.close() }
        assertTrue(cancelled.await(5, TimeUnit.SECONDS), "closing the window must cancel the scope")
        assertFalse(scope.isActive)

        view.unInit()
    }

    @Test
    fun `flow appends items in order on the FX thread`() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        val list = FXCollections.observableArrayList<Int>()
        val completed = CountDownLatch(1)
        val fxThreadFlags = Collections.synchronizedList(mutableListOf<Boolean>())
        list.addListener(ListChangeListener { fxThreadFlags.add(Platform.isFxApplicationThread()) })

        flowOf(1, 2, 3).onCompletion { completed.countDown() }.collectAsObservableList(scope, list)

        assertTrue(completed.await(5, TimeUnit.SECONDS))
        awaitUntil("the list must receive all emissions") { list.size == 3 }
        assertEquals(listOf(1, 2, 3), list.toList())
        assertTrue(fxThreadFlags.all { it }, "list changes must run on the FX thread")
        scope.cancel()
    }

    @Test
    fun `cancelled scope stops flow collection`() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        val source = MutableSharedFlow<Int>(replay = 1)
        val list = source.collectAsObservableList(scope)

        source.tryEmit(1)
        awaitUntil("the first emission must arrive") { list.size == 1 }
        runBlocking { scope.coroutineContext.job.cancelAndJoin() }

        source.tryEmit(2)
        runBlocking { delay(100) }
        assertEquals(1, list.size, "a cancelled scope must not append new emissions")
    }

    @Test
    fun `cancelled scope does not append an in-flight emission`() {
        val fxBlocked = CountDownLatch(1)
        val releaseFx = CountDownLatch(1)
        Platform.runLater {
            fxBlocked.countDown()
            try {
                releaseFx.await(5, TimeUnit.SECONDS)
            } catch (_: InterruptedException) {
            }
        }
        assertTrue(fxBlocked.await(5, TimeUnit.SECONDS))

        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        val source = MutableSharedFlow<Int>(extraBufferCapacity = 1)
        val list = FXCollections.observableArrayList<Int>()
        try {
            source.collectAsObservableList(scope, list)
            source.tryEmit(1)
            Thread.sleep(100) // let the collector suspend on the blocked FX dispatcher
            runBlocking { scope.coroutineContext.job.cancelAndJoin() }
        } finally {
            releaseFx.countDown()
        }

        runBlocking { delay(100) }
        assertTrue(list.isEmpty(), "an emission queued before cancellation must not be appended")
    }

    @Test
    fun `state flow property starts with the current value and updates on the FX thread`() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        val state = MutableStateFlow(1)
        val property = state.asProperty(scope)

        assertEquals(1, property.value)

        val updated = CountDownLatch(1)
        var updatedOnFxThread = false
        property.addListener { _, _, newValue ->
            if (newValue == 2) {
                updatedOnFxThread = Platform.isFxApplicationThread()
                updated.countDown()
            }
        }

        state.value = 2
        assertTrue(updated.await(5, TimeUnit.SECONDS))
        assertEquals(2, property.value)
        assertTrue(updatedOnFxThread, "StateFlow updates must arrive on the FX thread")

        runBlocking { scope.coroutineContext.job.cancelAndJoin() }
        state.value = 3
        runBlocking { delay(100) }
        assertEquals(2, property.value, "a cancelled scope must not update the property")
    }

    @Test
    fun `documented lifecycle and bridge examples compile`() {
        val view = object : View("Docs") {
            override val root = vbox { label("status") }
        }
        view.callOnDock()
        val scope = view.lifecycleScope
        val customers = FXCollections.observableArrayList<String>()
        flowOf("Ada").collectAsObservableList(scope, customers)

        val state = MutableStateFlow("ready")
        val status = state.asProperty(scope)
        val statusView = object : View("Status") {
            override val root = vbox { label(status) }
        }
        assertNotNull(statusView.root)

        view.callOnUndock()
        view.unInit()
    }

    private fun awaitUntil(message: String, condition: () -> Boolean) {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
        while (!condition()) {
            if (System.nanoTime() > deadline) throw AssertionError(message)
            Thread.sleep(10)
        }
    }
}
