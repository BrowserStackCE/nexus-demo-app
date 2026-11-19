plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.demobank.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.demobank.app"
        // Android 10 (API 29) through latest (tested up to Android 15 / API 35)
        minSdk = 29
        targetSdk = 35
        versionCode = 46
        versionName = "2.9.26"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
        // BrowserStack real devices are ARM; dropping x86/x86_64 ML Kit libs cuts APK size.
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }
    }

    buildTypes {
        release {
            // BrowserStack media injection doesn't support obfuscated (ProGuard/R8) apps.
            isMinifyEnabled = false
            isShrinkResources = false
            // Debug key so the release APK installs directly / uploads to BrowserStack (which re-signs).
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // AndroidX Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)

    // Compose + Material 3
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Navigation Compose
    implementation(libs.androidx.navigation.compose)

    // Fragment + AppCompat (BiometricPrompt + per-app locales for FR/ES via IP)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.appcompat)

    // Biometrics
    implementation(libs.androidx.biometric)

    // DataStore (local persistence)
    implementation(libs.androidx.datastore.preferences)

    // CameraX (in-app preview — required for BrowserStack image injection)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.camera.mlkit)
    implementation(libs.mlkit.barcode.scanning)

    // Networking — Retrofit + OkHttp (with logging interceptor for BrowserStack Network Logs)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)

    // Coil — image / video thumbnail loading
    implementation(libs.coil.compose)
    implementation(libs.coil.video)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // Espresso tests (app/src/androidTest), run on BrowserStack
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4) // tap / wait on app screens
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.espresso.intents)       // answer file / gallery pickers
    androidTestImplementation(libs.androidx.uiautomator)            // tap BrowserStack's biometric popup
}
