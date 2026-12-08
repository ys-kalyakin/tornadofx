package tornadofx.tests

import javafx.scene.Scene
import javafx.scene.layout.Pane
import javafx.stage.Stage
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.testfx.api.FxToolkit
import tornadofx.*
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class WorkspaceTabTest {
    val primaryStage: Stage = FxToolkit.registerPrimaryStage()

    @AfterEach
    fun cleanup() {
        FxToolkit.cleanupStages()
    }

    @Test
    fun `removing the docked tab unbinds the workspace title`() {
        val workspace = object : Workspace("Workspace") {}
        val view = object : View("View Title") {
            override val root = Pane()
        }
        view.init()

        FxToolkit.setupFixture {
            primaryStage.scene = Scene(workspace.root)
            primaryStage.show()
            workspace.navigationMode = Workspace.NavigationMode.Tabs
            workspace.dock(view)
        }

        val tab = view.owningTab
        assertNotNull(tab)

        FX.runAndWait { tab.tabPane.tabs.remove(tab) }
        FX.runAndWait { view.title = "Changed Title" }

        assertEquals("View Title", workspace.title)
    }
}
