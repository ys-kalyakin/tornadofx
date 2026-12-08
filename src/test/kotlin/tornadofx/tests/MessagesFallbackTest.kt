package tornadofx.tests

import org.junit.jupiter.api.Test
import tornadofx.FXResourceBundleControl
import java.util.Locale
import java.util.ResourceBundle
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MessagesFallbackTest {
    @Test
    fun `missing candidate returns null instead of throwing`() {
        val bundle = FXResourceBundleControl.newBundle(
                "tornadofx.tests.TestMessages",
                Locale.GERMANY,
                "java.properties",
                javaClass.classLoader,
                false
        )
        assertNull(bundle)
    }

    @Test
    fun `language-only bundle is used for a country locale`() {
        val bundle = ResourceBundle.getBundle("tornadofx.tests.TestMessages", Locale.GERMANY, FXResourceBundleControl)
        assertEquals("Hallo", bundle.getString("hello"))
    }
}
