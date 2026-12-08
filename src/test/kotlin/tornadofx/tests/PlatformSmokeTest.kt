package tornadofx.tests

import javafx.scene.Scene
import javafx.stage.Stage
import org.junit.jupiter.api.Test
import org.testfx.api.FxToolkit
import tornadofx.View
import tornadofx.label
import tornadofx.vbox
import kotlin.test.assertTrue

class PlatformSmokeTest {
    private val primaryStage: Stage = FxToolkit.registerPrimaryStage()

    @Test
    fun `toolkit renders a view`() {
        try {
            FxToolkit.setupFixture {
                val view = object : View() {
                    override val root = vbox { label("platform smoke") }
                }
                primaryStage.scene = Scene(view.root)
                primaryStage.show()
            }
            assertTrue(primaryStage.isShowing, "the platform smoke View must be shown")
        } finally {
            FxToolkit.cleanupStages()
        }
    }
}
