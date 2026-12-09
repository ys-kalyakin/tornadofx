package com.example.showcase

import javafx.application.Application
import javafx.beans.property.SimpleBooleanProperty
import javafx.beans.property.SimpleIntegerProperty
import javafx.beans.property.SimpleStringProperty
import javafx.scene.text.FontWeight
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import tornadofx.*

class GreetingController : Controller() {
    val greeting = "Hello from an injected controller"
    fun loadNames() = listOf("Ada", "Grace", "Edsger")
}

class Customer : JsonModelAuto {
    val idProperty = SimpleIntegerProperty()
    var id by idProperty
    val nameProperty = SimpleStringProperty()
    var name by nameProperty
}

@Serializable
data class CustomerDto(val id: Int, val name: String)

class ShowcaseView : View("TornadoFX Showcase") {
    private val controller: GreetingController by inject()
    private val api: Rest by inject()
    private val asyncStatus = SimpleStringProperty("Idle")
    private val jsonStatus = SimpleStringProperty("")

    init {
        api.baseURI = "https://example.invalid/api"
    }

    override val root = vbox(12.0) {
        paddingAll = 20.0

        label("TornadoFX Showcase") {
            addClass(ShowcaseStyles.card)
            style {
                fontSize = 26.px
                fontWeight = FontWeight.BOLD
            }
        }

        hbox(12.0) {
            vbox(8.0) {
                label("Views & dependency injection")
                label(controller.greeting)
            }
            vbox(8.0) {
                label("Type-safe builders & CSS") {
                    addClass(ShowcaseStyles.card)
                }
                hbox(8.0) {
                    textfield { promptText = "Type here" }
                    button("Builder button") { }
                }
            }
        }

        hbox(12.0) {
            vbox(8.0) {
                label("Async")
                label(asyncStatus)
                button("Run async task").action {
                    asyncStatus.value = "Loading..."
                    runAsync {
                        Thread.sleep(300)
                        "Loaded ${controller.loadNames().size} names"
                    } ui {
                        asyncStatus.value = it
                    }
                }
            }
            vbox(8.0) {
                label("REST & serialization")
                label("REST base URI: ${api.baseURI}")
                label(jsonStatus)
                button("Preview JSON").action {
                    val model = Customer().apply {
                        id = 1
                        name = "Ada"
                    }
                    val dto = CustomerDto(2, "Grace")
                    jsonStatus.value = "${model.toJSON()} / ${Json.encodeToString(dto)}"
                }
            }
        }

        vbox(8.0) {
            label("Workspace & Wizard")
            button("Open wizard").action {
                find<DemoWizard>().openModal()
            }
        }

        vbox(8.0) {
            label("Custom controls")
            squeezebox(multiselect = false) {
                titledpane("SqueezeBox") {
                    label("A framework-provided custom control.")
                }
                titledpane("Another pane") {
                    label("Panes collapse independently when multiselect is off.")
                }
            }
        }
    }
}

class ShowcaseStyles : Stylesheet() {
    companion object {
        val card by cssclass()
    }

    init {
        card {
            padding = box(12.px)
            backgroundColor += c("#eef3f8")
        }
    }
}

class DemoWizard : Wizard("Demo wizard", "A two-page TornadoFX wizard") {
    init {
        add<DemoStepOne>()
        add<DemoStepTwo>()
    }
}

class DemoStepOne : View("Step one") {
    override val complete = SimpleBooleanProperty(true)
    override val root = form {
        fieldset("Step one") {
            label("The wizard validates each page before allowing Next.")
        }
    }
}

class DemoStepTwo : View("Step two") {
    override val complete = SimpleBooleanProperty(true)
    override val root = form {
        fieldset("Step two") {
            label("Finish closes the wizard and returns to the showcase.")
        }
    }
}

class ShowcaseApp : WorkspaceApp(ShowcaseView::class, ShowcaseStyles::class)

fun main(args: Array<String>) = Application.launch(ShowcaseApp::class.java, *args)
