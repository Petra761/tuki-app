import com.diffplug.spotless.LineEnding

// La tarea sincronizarAgentes se agrega en su propio ticket.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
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
    description =
        "Revisa formato, lint, build y tests. Es lo que hay que correr antes de subir una rama."
    dependsOn(
        "spotlessCheck",
        ":app:lintDebug",
        ":app:assembleDebug",
        ":app:testDebugUnitTest",
    )
}
