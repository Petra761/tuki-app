import com.diffplug.spotless.LineEnding

// La tarea sincronizarAgentes se agrega en su propio ticket.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.spotless)
}

// Formato de Kotlin: spotlessCheck lo revisa y spotlessApply lo corrige. Las reglas de
// ktlint salen del .editorconfig.
spotless {
    // Fijo, como en .gitattributes: así el resultado es el mismo en Windows.
    lineEndings = LineEnding.UNIX
    kotlin {
        target("android/app/src/**/*.kt")
        ktlint(libs.versions.ktlint.get())
    }
    kotlinGradle {
        target("*.gradle.kts", "android/app/*.gradle.kts")
        ktlint(libs.versions.ktlint.get())
    }
}

tasks.register("verificar") {
    group = "verification"
    description = "Revisa la app y el backend. Es lo que hay que correr antes de subir una rama."
    dependsOn("verificarApp", "verificarBackend")
}

tasks.register("verificarApp") {
    group = "verification"
    description = "Revisa formato, lint, build y tests de la app. No necesita .NET ni Docker."
    dependsOn(
        "spotlessCheck",
        ":app:lintDebug",
        ":app:assembleDebug",
        ":app:testDebugUnitTest",
    )
}

tasks.register("verificarBackend") {
    group = "verification"
    description = "Revisa formato, build y tests del backend. Necesita .NET 10 y Docker."
    dependsOn("backendFormatCheck", "backendTest")
}

// Los mismos comandos que corre el CI (.github/workflows/ci.yml).
val backendToolRestore = dotnetTask("backendToolRestore", "tool", "restore")

dotnetTask("backendFormatCheck", "csharpier", "check", ".") {
    dependsOn(backendToolRestore)
}

// Los avisos del compilador son errores (Directory.Build.props), así que hace de lint.
val backendBuild =
    dotnetTask("backendBuild", "build", "Tuki.slnx", "--configuration", "Release")

dotnetTask("backendTest", "test", "Tuki.slnx", "--no-build", "--configuration", "Release") {
    dependsOn(backendBuild)
}

fun dotnetTask(name: String, vararg arguments: String, configure: Exec.() -> Unit = {}) =
    tasks.register<Exec>(name) {
        workingDir = file("backend")
        commandLine("dotnet", *arguments)
        environment("DOTNET_NOLOGO", "true")
        doFirst {
            val folders = System.getenv("PATH").orEmpty().split(File.pathSeparator)
            if (folders.none { File(it, "dotnet").exists() || File(it, "dotnet.exe").exists() }) {
                throw GradleException(
                    "No se encontró .NET 10, que hace falta para revisar el backend. " +
                        "Si tu cambio es solo de la app, corre verificarApp.",
                )
            }
        }
        configure()
    }
