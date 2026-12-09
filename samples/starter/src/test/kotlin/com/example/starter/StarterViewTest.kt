package com.example.starter

import javafx.scene.Scene
import javafx.stage.Stage
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.testfx.api.FxToolkit
import tornadofx.find

class StarterViewTest {
    private val stage: Stage = FxToolkit.registerPrimaryStage()

    @Test
    fun `initial view renders`() {
        try {
            FxToolkit.setupFixture {
                val view = find<StarterView>()
                stage.scene = Scene(view.root, 640.0, 480.0)
                stage.show()
            }
            assertTrue(stage.isShowing, "the starter view must be shown")
            assertTrue(stage.scene.root.lookupAll(".label").isNotEmpty(), "the starter view must contain labels")
        } finally {
            FxToolkit.cleanupStages()
        }
    }
}
