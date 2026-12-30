plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.room)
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

    // Lets Robolectric tests, which run on the PC, use the app's strings and theme.
    testOptions.unitTests.isIncludeAndroidResources = true
}

// Room writes the table layout here for each database version, so a later migration can be checked against it.
room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.webkit)
    implementation(libs.androidx.browser)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)

    implementation(libs.hilt.android)
    implementation(libs.hilt.viewmodel.compose)
    ksp(libs.hilt.compiler)
    // Hilt 2.61 brings a reader for Kotlin 2.4 class files. This gives it the one for our Kotlin version.
    annotationProcessor(libs.kotlin.metadata.jvm)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
}
