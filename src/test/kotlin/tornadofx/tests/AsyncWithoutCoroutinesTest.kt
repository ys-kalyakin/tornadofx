package tornadofx.tests

import org.junit.jupiter.api.Test
import java.io.File
import java.net.URLClassLoader
import java.util.concurrent.TimeUnit
import kotlin.jvm.functions.Function2
import kotlin.test.assertEquals

class AsyncWithoutCoroutinesTest {
    @Test
    fun `classic task works when kotlinx-coroutines is unavailable`() {
        val classpath = (System.getProperty("surefire.test.class.path") ?: System.getProperty("java.class.path"))
                .split(File.pathSeparator)
                .map { File(it).toURI().toURL() }
                .toTypedArray()

        val loader = object : URLClassLoader(classpath, ClassLoader.getSystemClassLoader()) {
            override fun loadClass(name: String, resolve: Boolean): Class<*> {
                if (name.startsWith("kotlinx.coroutines.")) throw ClassNotFoundException(name)
                if (name.startsWith("tornadofx.")) return findClass(name).also { if (resolve) resolveClass(it) }
                return super.loadClass(name, resolve)
            }
        }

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
}
