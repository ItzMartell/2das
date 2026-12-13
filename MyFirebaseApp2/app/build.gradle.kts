plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
    alias(libs.plugins.google.firebase.crashlytics)
}

android {
    namespace = "com.example.myfirebaseapp"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.myfirebaseapp"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Firebase (el BoM controla las versiones de todos los módulos)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)      // Crashlytics lo usa para breadcrumbs y sesiones sin fallos
    implementation(libs.firebase.crashlytics)    // Crashlytics
    implementation(libs.firebase.auth)           // Authentication
    implementation(libs.firebase.database)       // Realtime Database
    implementation(libs.firebase.firestore)      // Cloud Firestore
    implementation(libs.firebase.appcheck.playintegrity) // App Check + Play Integrity (release)
    implementation(libs.firebase.appcheck.debug)         // App Check proveedor debug (emuladores / debug)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
