package com.example.showcase

import javafx.scene.Scene
import javafx.stage.Stage
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.testfx.api.FxToolkit
import tornadofx.find

class ShowcaseSmokeTest {
    private val stage: Stage = FxToolkit.registerPrimaryStage()

    @Test
    fun `initial showcase screen renders`() {
        try {
            FxToolkit.setupFixture {
                val view = find<ShowcaseView>()
                stage.scene = Scene(view.root, 900.0, 700.0)
                stage.show()
            }
            assertTrue(stage.isShowing, "the showcase view must be shown")
            assertTrue(stage.scene.root.lookupAll(".label").isNotEmpty(), "the showcase must contain labels")
        } finally {
            FxToolkit.cleanupStages()
        }
    }
}
