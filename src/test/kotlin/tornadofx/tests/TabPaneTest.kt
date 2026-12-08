package tornadofx.tests

import javafx.beans.property.SimpleBooleanProperty
import javafx.scene.Scene
import javafx.scene.control.Tab
import javafx.scene.control.TabPane
import javafx.stage.Stage
import org.junit.jupiter.api.Test
import org.testfx.api.FxToolkit
import tornadofx.FX
import tornadofx.visibleWhen
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TabPaneTest {
    val primaryStage: Stage = FxToolkit.registerPrimaryStage()

    @Test
    fun `visibleWhen re-adds a hidden tab`() {
        val pane = TabPane()
        val tab = Tab("tab")
        val visible = SimpleBooleanProperty(true)

        FxToolkit.setupFixture {
            primaryStage.scene = Scene(pane)
            primaryStage.show()
            pane.tabs.add(tab)
            tab.visibleWhen(visible)
        }

        FX.runAndWait { visible.value = false }
        assertFalse(tab in pane.tabs)

        FX.runAndWait { visible.value = true }
        assertTrue(tab in pane.tabs)

        FxToolkit.cleanupStages()
    }
}
