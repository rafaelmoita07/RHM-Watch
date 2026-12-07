plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "pt.rhm.watchfaces.wear"
    compileSdk = 36

    defaultConfig {
        // Keep the same app ID as the phone companion for the Wearable Data Layer.
        applicationId = "pt.rhm.watchfaces"
        minSdk = 36
        targetSdk = 36
        versionCode = 6
        versionName = "0.6.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("com.google.android.gms:play-services-wearable:20.0.1")
    implementation("androidx.wear.watchfacepush:watchfacepush:1.0.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
}
