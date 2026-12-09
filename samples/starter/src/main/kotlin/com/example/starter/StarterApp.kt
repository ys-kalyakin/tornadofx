package com.example.starter

import javafx.application.Application
import javafx.scene.text.FontWeight
import tornadofx.*

class StarterView : View("TornadoFX Starter") {
    override val root = vbox(16.0) {
        paddingAll = 24.0
        label(messages["starter.greeting"]) {
            addClass(StarterStyles.heading)
        }
        label(messages["starter.hint"])
        button(messages["starter.action"]) {
            action {
                label(messages["starter.hello"])
            }
        }
    }
}

class StarterStyles : Stylesheet() {
    companion object {
        val heading by cssclass()
    }

    init {
        heading {
            fontSize = 28.px
            fontWeight = FontWeight.BOLD
        }
    }
}

class StarterApp : App(StarterView::class, StarterStyles::class)

fun main(args: Array<String>) = Application.launch(StarterApp::class.java, *args)
