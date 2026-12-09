import org.gradle.api.plugins.JavaPluginExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.openjfx.gradle.JavaFXOptions

plugins {
    kotlin("jvm") version "2.4.21" apply false
    kotlin("plugin.serialization") version "2.4.21" apply false
    id("org.openjfx.javafxplugin") version "0.1.0" apply false
}

allprojects {
    group = "io.github.ys-kalyakin.samples"
    version = "0.1.0"
}

subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")
    apply(plugin = "org.openjfx.javafxplugin")
    apply(plugin = "application")

    val tornadofxVersion = providers.gradleProperty("tornadofxVersion").get()
    val javafxVersion = providers.gradleProperty("javafxVersion").get()

    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    extensions.configure<JavaFXOptions> {
        version = javafxVersion
        modules = listOf("javafx.controls", "javafx.fxml")
    }

    tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
        compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
    }

    dependencies {
        "implementation"("io.github.ys-kalyakin:tornadofx:$tornadofxVersion") {
            exclude(group = "org.openjfx")
        }
        "testImplementation"("org.junit.jupiter:junit-jupiter:5.14.4")
        "testRuntimeOnly"("org.junit.platform:junit-platform-launcher:1.14.4")
        "testImplementation"("org.testfx:testfx-core:4.0.18")
        "testImplementation"("org.testfx:openjfx-monocle:21.0.2")
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        systemProperty("glass.platform", "Monocle")
        systemProperty("monocle.platform", "Headless")
        systemProperty("prism.order", "sw")
        systemProperty("testfx.robot", "glass")
    }
}
