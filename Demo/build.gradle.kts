plugins {
    id("com.android.application")
    kotlin("plugin.compose")
}

kotlin { jvmToolchain(17) }

android {
    namespace = "com.kankoda.langlot.demo"
    compileSdk = 37

    defaultConfig {
        // The demo license only works for this application ID. Use your own license if you change it.
        applicationId = "com.kankoda.langlot.demo"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        compose = true
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            // Signs the release build with the debug key, so that it can be installed for testing.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

dependencies {
    implementation("com.kankoda:langlot:1.0.0")

    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.material3:material3:1.4.0")
    implementation("androidx.compose.material:material-icons-core:1.7.8")
    implementation("androidx.compose.ui:ui:1.11.2")
    implementation("androidx.compose.ui:ui-tooling-preview:1.11.2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    debugImplementation("androidx.compose.ui:ui-tooling:1.11.2")
}
