import java.util.Properties

plugins {
    id("com.android.application")
}

val signingProperties = Properties()
val signingPropertiesFile = rootProject.file("local.properties")
if (signingPropertiesFile.isFile) {
    signingPropertiesFile.inputStream().use { signingProperties.load(it) }
}

android {
    namespace = "pt.rhm.watchfaces.midnightclassic"
    compileSdk = 36

    defaultConfig {
        applicationId = "pt.rhm.watchfaces.watchfacepush.midnightclassic"
        minSdk = 36
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    signingConfigs {
        create("watchFacePush") {
            storeFile = rootProject.file("${System.getProperty("user.home")}/.android/rhm-watchface-push.jks")
            storePassword = signingProperties.getProperty("rhmWatchFaceStorePassword", "")
            keyAlias = "rhm-watchface-push"
            keyPassword = signingProperties.getProperty("rhmWatchFaceKeyPassword", "")
        }
    }

    buildTypes {
        debug { isMinifyEnabled = false }
        release {
            isMinifyEnabled = true
            isShrinkResources = false
            signingConfig = signingConfigs.getByName("watchFacePush")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    buildFeatures { buildConfig = false }
}
