package tornadofx.tests

import org.junit.jupiter.api.Test
import tornadofx.Rest
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.net.URI
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RestResponseTest {
    private fun response(status: Int) = object : Rest.Response {
        override val request = object : Rest.Request {
            override val seq = 1L
            override val method = Rest.Request.Method.GET
            override val uri = URI.create("http://localhost/")
            override val entity: Any? = null
            override var properties: MutableMap<Any, Any> = mutableMapOf()
            override fun addHeader(name: String, value: String) {}
            override fun getHeader(name: String): String? = null
            override fun execute(): Rest.Response = throw UnsupportedOperationException()
            override fun reset() {}
        }
        override val statusCode = status
        override val reason = ""
        override fun text(): String? = null
        override fun consume() = this
        override fun close() {}
        override fun content(): InputStream = ByteArrayInputStream(ByteArray(0))
        override fun bytes(): ByteArray = ByteArray(0)
        override val headers = emptyMap<String, List<String>>()
    }

    @Test
    fun `ok accepts every 2xx status`() {
        assertTrue(response(200).ok())
        assertTrue(response(201).ok())
        assertTrue(response(204).ok())
        assertFalse(response(304).ok())
        assertFalse(response(400).ok())
    }
}
