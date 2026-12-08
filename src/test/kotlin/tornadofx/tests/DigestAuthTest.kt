package tornadofx.tests

import org.junit.jupiter.api.Test
import tornadofx.DigestAuthContext
import tornadofx.Rest
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.net.URI
import java.security.MessageDigest
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DigestAuthTest {
    private fun md5(value: String): String =
            MessageDigest.getInstance("MD5").digest(value.toByteArray()).joinToString("") { "%02x".format(it.toInt() and 0xff) }

    private class FakeRequest(private val target: URI) : Rest.Request {
        override val seq = 1L
        override val method = Rest.Request.Method.GET
        override val uri = target
        override val entity: Any? = null
        override var properties: MutableMap<Any, Any> = mutableMapOf()
        private val headers = mutableMapOf<String, String>()

        override fun addHeader(name: String, value: String) {
            headers[name] = value
        }

        override fun getHeader(name: String): String? = headers[name]
        override fun execute(): Rest.Response = throw UnsupportedOperationException()
        override fun reset() {}
    }

    private class FakeResponse(
            override val statusCode: Int,
            override val headers: Map<String, List<String>>
    ) : Rest.Response {
        override val request = FakeRequest(URI.create("http://localhost/"))
        override val reason = ""
        override fun text(): String? = null
        override fun consume() = this
        override fun close() {}
        override fun content(): InputStream = ByteArrayInputStream(ByteArray(0))
        override fun bytes(): ByteArray = ByteArray(0)
    }

    @Test
    fun `digest header uses the same nonce count and uri it hashes`() {
        val context = DigestAuthContext("user", "pass").apply {
            nonce = "abc"
            realm = "realm"
            qop = "auth"
            algorithm = "MD5"
        }
        val request = FakeRequest(URI.create("http://localhost/api/items?x=1"))

        context.interceptRequest(request)

        val header = request.getHeader("Authorization")!!
        val cnonce = Regex("cnonce=\"([^\"]+)\"").find(header)!!.groupValues[1]
        val ha1 = md5("user:realm:pass")
        val ha2 = md5("GET:/api/items?x=1")
        val expected = md5("$ha1:abc:00000001:$cnonce:auth:$ha2")

        assertTrue(header.contains("nc=00000001"), header)
        assertTrue(header.contains("uri=\"/api/items?x=1\""), header)
        assertTrue(header.contains("response=\"$expected\""), header)
    }

    @Test
    fun `quoted nextnonce is stored without quotes`() {
        val context = DigestAuthContext("user", "pass").apply {
            nonce = "old"
            realm = "realm"
            algorithm = "MD5"
        }

        context.interceptResponse(FakeResponse(200, mapOf("Authentication-Info" to listOf("nextnonce=\"new\",qop=auth"))))

        val request = FakeRequest(URI.create("http://localhost/api/items"))
        context.interceptRequest(request)

        val header = request.getHeader("Authorization")!!
        assertTrue(header.contains("nonce=\"new\""), header)
        assertFalse(header.contains("nonce=\"\"new\"\""), header)
    }
}
