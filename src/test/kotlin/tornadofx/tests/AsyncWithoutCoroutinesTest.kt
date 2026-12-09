package tornadofx.tests

import javafx.scene.layout.Pane
import javafx.stage.Stage
import org.junit.jupiter.api.Test
import org.testfx.api.FxToolkit
import tornadofx.View
import java.io.File
import java.net.URLClassLoader
import java.util.concurrent.TimeUnit
import kotlin.jvm.functions.Function2
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class AsyncWithoutCoroutinesTest {
    private val primaryStage: Stage = FxToolkit.registerPrimaryStage()

    class RestrictedView : View() {
        override val root = Pane()
    }

    @Test
    fun `classic task works when kotlinx-coroutines is unavailable`() {
        val loader = restrictedLoader()

        val asyncKt = loader.loadClass("tornadofx.AsyncKt")
        val body = object : Function2<Any?, Any?, Any?> {
            override fun invoke(p1: Any?, p2: Any?): Any = 42
        }
        val taskMethod = asyncKt.methods.first {
            it.name == "task" && it.parameterCount == 2 && it.parameterTypes[1] == Function2::class.java
        }

        val task = taskMethod.invoke(null, null, body) as javafx.concurrent.Task<*>
        assertEquals(42, task.get(10, TimeUnit.SECONDS))
    }

    @Test
    fun `components load without loading coroutine or flow classes`() {
        val loaded = mutableSetOf<String>()
        val loader = restrictedLoader(loaded)

        val uiComponent = loader.loadClass("tornadofx.UIComponent")
        val viewClass = loader.loadClass("tornadofx.tests.AsyncWithoutCoroutinesTest\$RestrictedView")
        loader.loadClass("tornadofx.Component")

        assertNotNull(RestrictedView().root)
        assertTrue(uiComponent.isAssignableFrom(viewClass))
        assertTrue(
                loaded.none { it.startsWith("kotlinx.coroutines.") || it == "tornadofx.FlowKt" },
                "component loading must not pull in coroutine or Flow classes: $loaded"
        )
    }

    private fun restrictedLoader(loaded: MutableSet<String> = mutableSetOf()): URLClassLoader {
        val classpath = (System.getProperty("surefire.test.class.path") ?: System.getProperty("java.class.path"))
                .split(File.pathSeparator)
                .map { File(it).toURI().toURL() }
                .toTypedArray()

        return object : URLClassLoader(classpath, ClassLoader.getSystemClassLoader()) {
            override fun loadClass(name: String, resolve: Boolean): Class<*> {
                if (name.startsWith("kotlinx.coroutines.")) throw ClassNotFoundException(name)
                loaded += name
                if (name.startsWith("tornadofx.")) {
                    findLoadedClass(name)?.let { return it }
                    return findClass(name).also { if (resolve) resolveClass(it) }
                }
                return super.loadClass(name, resolve)
            }
        }
    }
}
