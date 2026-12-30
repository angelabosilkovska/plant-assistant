plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.room)
}

// The chat page. Its bridge to Kotlin works for this exact address only.
val hostedPage = "https://plant-assistant-android.vercel.app"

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
            // To work on the page itself, build with -PpageOrigin=http://localhost:5173. The README has the steps.
            val pageOrigin = providers.gradleProperty("pageOrigin").getOrElse(hostedPage)
            buildConfigField("String", "PAGE_ORIGIN", "\"$pageOrigin\"")
        }
        release {
            buildConfigField("String", "PAGE_ORIGIN", "\"$hostedPage\"")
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
