import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use(::load)
    }
}

android {
    namespace = "bo.tuki.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "bo.tuki.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "0.2.0"
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", googleWebClientId())
        buildConfigField("String", "GITHUB_CLIENT_ID", githubClientId())
    }

    // Sin la clave (en el CI o en otra PC) el release compila igual, pero queda sin firmar.
    // Ver docs/proceso/publicar-la-app.md.
    val keystorePath = providers.gradleProperty("tuki.signing.storeFile").orNull
    if (!keystorePath.isNullOrBlank()) {
        signingConfigs {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = providers.gradleProperty("tuki.signing.storePassword").orNull
                keyAlias = providers.gradleProperty("tuki.signing.keyAlias").orNull
                keyPassword = providers.gradleProperty("tuki.signing.keyPassword").orNull
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField("String", "API_BASE_URL", apiUrl("tuki.apiUrl.debug"))
        }
        release {
            buildConfigField("String", "API_BASE_URL", apiUrl("tuki.apiUrl.release"))
            signingConfig = signingConfigs.findByName("release")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    // Robolectric necesita los recursos para componer pantallas en la JVM.
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.googleid)
    implementation(libs.kotlinx.serialization.json)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)
    implementation(platform(libs.okhttp.bom))
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    debugImplementation(libs.androidx.compose.ui.tooling)
    testImplementation(libs.junit)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.robolectric)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

// URL del Gateway desde local.properties (si se define localmente) o gradle.properties.
fun apiUrl(property: String): String {
    val value = localProperties.getProperty(property)
        ?.takeIf { it.isNotBlank() }
        ?: providers.gradleProperty(property).getOrElse("")
    return "\"${value.trim()}\""
}

// Client ID web de Google (público, no secreto) desde propiedad Gradle o local.properties.
fun googleWebClientId(): String {
    val value = providers.gradleProperty("tuki.googleClientId")
        .orNull
        ?.takeIf { it.isNotBlank() }
        ?: localProperties.getProperty("tuki.googleClientId").orEmpty()
    return "\"${value.trim()}\""
}

// Client ID de la OAuth App de GitHub (público, no secreto) desde propiedad Gradle o local.properties.
fun githubClientId(): String {
    val value = providers.gradleProperty("tuki.githubClientId")
        .orNull
        ?.takeIf { it.isNotBlank() }
        ?: localProperties.getProperty("tuki.githubClientId").orEmpty()
    return "\"${value.trim()}\""
}
