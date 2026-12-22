import java.util.Properties

// AGP 9 compiles Kotlin by itself, so there is no separate kotlin-android plugin.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// Optional overrides in android/local.properties (not committed):
//   api.debugUrl=http://10.0.2.2:8000/api/   (test against Django on this laptop from the emulator)
//   api.releaseUrl=https://your-backend.onrender.com/api/
val localProps = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
val debugApiUrl = localProps.getProperty("api.debugUrl", "https://nuestro-viaje-api.onrender.com/api/")
val releaseApiUrl = localProps.getProperty("api.releaseUrl", "https://nuestro-viaje-api.onrender.com/api/")

android {
    namespace = "com.nuestroviaje.app"
    // Compose 1.13 and Coil 3.7 need Android API 37.1 to compile against.
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "io.github.jessicabasantes.nuestroviaje" // unique, so no one else has it registered
        minSdk = 29 // Android 10
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"

        buildConfigField("String", "API_BASE_URL", "\"$debugApiUrl\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            buildConfigField("String", "API_BASE_URL", "\"$releaseApiUrl\"")
        }
    }

    // Songs in assets/music are read straight from the APK, so keep them uncompressed.
    androidResources {
        noCompress += listOf("mp3", "m4a", "ogg", "wav", "aac", "flac")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.datastore.preferences)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons)
    debugImplementation(libs.compose.ui.tooling)

    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
}
