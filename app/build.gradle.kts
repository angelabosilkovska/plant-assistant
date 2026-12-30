plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
}

// AGP 9 compiles Kotlin itself, so there is no kotlin-android plugin.
android {
    namespace = "io.github.angelabosilkovska.plantassistant"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "io.github.angelabosilkovska.plantassistant"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        debug {
            // The page served by `npm run dev`, reached over USB with `adb reverse tcp:5173 tcp:5173`.
            buildConfigField("String", "PAGE_ORIGIN", "\"http://localhost:5173\"")
        }
        release {
            // Not deployed yet. `.invalid` never resolves, so a release build cannot load someone else's page.
            buildConfigField("String", "PAGE_ORIGIN", "\"https://plant-assistant.invalid\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.webkit)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.junit)
}
