package com.example.packaging

import javafx.animation.PauseTransition
import javafx.application.Application
import javafx.application.Platform
import javafx.fxml.FXMLLoader
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import javafx.stage.Stage
import javafx.util.Duration
import tornadofx.*

class PackagingView : View("TornadoFX Packaging") {
    override val root = FXMLLoader(javaClass.getResource("/com/example/packaging/main.fxml")).load<VBox>().apply {
        label(messages["packaging.greeting"])
    }

    init {
        check(messages["packaging.greeting"] != "[packaging.greeting]") {
            "i18n bundle is missing packaging.greeting"
        }
    }
}

class PackagingStyles : Stylesheet() {
    init {
        label {
            fontSize = 18.px
            textFill = Color.DARKBLUE
        }
    }
}

class PackagingApp : App(PackagingView::class, PackagingStyles::class) {
    override fun start(stage: Stage) {
        super.start(stage)
        if (parameters.raw.contains("--smoke")) {
            PauseTransition(Duration.millis(250.0)).apply {
                setOnFinished {
                    Platform.exit()
                }
            }.play()
        }
    }
}

fun main(args: Array<String>) = Application.launch(PackagingApp::class.java, *args)
