import com.diffplug.spotless.LineEnding

// Las tareas verificar y sincronizarAgentes se agregan en sus propios tickets.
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
