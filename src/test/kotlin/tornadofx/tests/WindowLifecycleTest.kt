package tornadofx.tests

import javafx.scene.Scene
import javafx.scene.control.TabPane
import javafx.scene.layout.Pane
import javafx.stage.Stage
import org.junit.jupiter.api.Test
import org.testfx.api.FxToolkit
import tornadofx.*
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class WindowLifecycleTest {
    val primaryStage: Stage = FxToolkit.registerPrimaryStage()

    @Test
    fun `closing a tabbed view removes the tab and keeps the window open`() {
        val pane = TabPane()
        val view = object : View("Tab View") {
            override val root = pane()
        }
        view.init()

        FxToolkit.setupFixture {
            primaryStage.scene = Scene(pane)
            primaryStage.show()
            pane += view
        }

        assertNotNull(view.owningTab)

        FX.runAndWait { view.close() }

        assertTrue(primaryStage.isShowing, "closing a tab must not close the application window")
        assertTrue(pane.tabs.isEmpty(), "closing a tabbed view must remove its tab")

        FxToolkit.cleanupStages()
    }

    @Test
    fun `closing a modal unbinds the stage title`() {
        val view = object : View("Original Title") {
            override val root = pane()
        }

        FxToolkit.setupFixture {
            FX.setPrimaryStage(FX.defaultScope, primaryStage)
            primaryStage.scene = Scene(Pane())
            primaryStage.show()
        }

        var opened: Stage? = null
        FX.runAndWait { opened = view.openModal() }
        val modal = requireNotNull(opened)
        assertTrue(modal.isShowing)

        FX.runAndWait {
            modal.close()
            view.title = "Changed Title"
        }

        assertEquals("Original Title", modal.title, "a closed modal must not follow the view title")
        assertFalse(modal.isShowing)

        FxToolkit.cleanupStages()
    }
}
