import java.io.File
import java.util.zip.ZipFile

plugins {
    application
}

application {
    mainClass.set("com.example.packaging.PackagingAppKt")
}

java {
    modularity.inferModulePath.set(true)
}

tasks.compileJava {
    doFirst {
        val modulePath = configurations.named("compileClasspath").get().asPath
        options.compilerArgs.addAll(listOf("--module-path", modulePath))
    }
}

val isWindows = System.getProperty("os.name").startsWith("Windows")
val javaHome = File(System.getProperty("java.home"))
val executableSuffix = if (isWindows) ".exe" else ""

val runtimeImageDir = layout.buildDirectory.dir("image/runtime")
val applicationImageDir = layout.buildDirectory.dir("image")
val jpackageDir = layout.buildDirectory.dir("jpackage")

tasks.register<Exec>("jlink") {
    group = "distribution"
    description = "Builds a jlink runtime image and a runnable application image."
    dependsOn("installDist")

    val runtimeDir = runtimeImageDir.get().asFile
    val imageDir = applicationImageDir.get().asFile
    val installLib = layout.buildDirectory.dir("install/packaging/lib").get().asFile

    doFirst {
        project.delete(runtimeDir, imageDir)
        val bundledJavaFx = File(javaHome, "jmods/javafx.base.jmod").isFile
        val javaFxJars = configurations.named("runtimeClasspath").get().files
            .filter { it.name.startsWith("javafx-") }
        check(bundledJavaFx || javaFxJars.isNotEmpty()) { "No JavaFX modules found" }

        val args = mutableListOf(File(javaHome, "bin/jlink$executableSuffix").absolutePath)
        if (!bundledJavaFx) {
            args += listOf("--module-path", javaFxJars.joinToString(File.pathSeparator))
        }
        args += listOf(
            "--add-modules", "javafx.controls,javafx.fxml,java.logging",
            "--output", runtimeDir.absolutePath,
            "--strip-debug",
            "--no-header-files",
            "--no-man-pages"
        )
        commandLine(args)
    }

    doLast {
        val libDir = File(imageDir, "lib")
        project.copy {
            from(installLib)
            into(libDir)
            exclude("javafx-*.jar")
        }

        val binDir = File(imageDir, "bin")
        binDir.mkdirs()
        File(binDir, "packaging").apply {
            writeText(
                """
                #!/bin/sh
                DIR=${'$'}(CDPATH= cd -- "${'$'}(dirname -- "${'$'}0")/.." && pwd)
                exec "${'$'}DIR/runtime/bin/java" --add-modules javafx.controls,javafx.fxml,java.logging -cp "${'$'}DIR/lib/*" com.example.packaging.PackagingAppKt "${'$'}@"
                """.trimIndent() + "\n"
            )
            setExecutable(true)
        }
        File(binDir, "packaging.bat").writeText(
            """
            @echo off
            set DIR=%~dp0..
            "%DIR%\runtime\bin\java.exe" --add-modules javafx.controls,javafx.fxml,java.logging -cp "%DIR%\lib\*" com.example.packaging.PackagingAppKt %*
            """.trimIndent() + "\n"
        )
    }
}

tasks.register<Exec>("jpackage") {
    group = "distribution"
    description = "Builds a native application image from the jlink runtime."
    dependsOn("jlink")

    val runtimeDir = runtimeImageDir.get().asFile
    val imageDir = applicationImageDir.get().asFile
    val outputDir = jpackageDir.get().asFile
    val appJar = tasks.named<Jar>("jar").get().archiveFileName.get()

    doFirst {
        project.delete(outputDir)
        commandLine(
            File(javaHome, "bin/jpackage$executableSuffix").absolutePath,
            "--type", "app-image",
            "--name", "TornadoFXPackaging",
            "--input", File(imageDir, "lib").absolutePath,
            "--main-jar", appJar,
            "--main-class", "com.example.packaging.PackagingAppKt",
            "--runtime-image", runtimeDir.absolutePath,
            "--dest", outputDir.absolutePath,
            "--java-options", "-Dfile.encoding=UTF-8",
            "--java-options", "--add-modules=javafx.controls,javafx.fxml,java.logging"
        )
    }
}

tasks.register("verifyPackaging") {
    group = "verification"
    description = "Checks that the jlink image and application resources are present."
    dependsOn("jlink")

    val runtimeDir = runtimeImageDir.get().asFile
    val imageDir = applicationImageDir.get().asFile
    val appJar = tasks.named<Jar>("jar").get().archiveFile.get().asFile

    doLast {
        val runtimeJava = File(runtimeDir, "bin/java$executableSuffix")
        check(runtimeJava.isFile) { "jlink runtime is missing ${runtimeJava.path}" }

        val modules = project.providers.exec {
            commandLine(runtimeJava.absolutePath, "--list-modules")
        }.standardOutput.asText.get()
        check(modules.lineSequence().any { it.startsWith("javafx.controls@") }) {
            "jlink runtime does not contain javafx.controls"
        }
        check(modules.lineSequence().any { it.startsWith("javafx.fxml@") }) {
            "jlink runtime does not contain javafx.fxml"
        }

        ZipFile(appJar).use { zip ->
            check(zip.getEntry("com/example/packaging/main.fxml") != null) {
                "application jar is missing main.fxml"
            }
            check(zip.getEntry("Messages.properties") != null) {
                "application jar is missing Messages.properties"
            }
            check(zip.getEntry("module-info.class") != null) {
                "application jar is missing module-info.class"
            }
        }

        check(File(imageDir, "bin/packaging").isFile) { "application launcher is missing" }
    }
}

tasks.named("check") {
    dependsOn("verifyPackaging")
}
