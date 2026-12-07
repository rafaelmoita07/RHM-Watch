import java.util.Properties

plugins {
    id("com.android.application")
}

val watchFaceSigningProperties = Properties()
val signingPropertiesFile = rootProject.file("local.properties")

if (signingPropertiesFile.isFile) {
    signingPropertiesFile.inputStream().use { input ->
        watchFaceSigningProperties.load(input)
    }
}

android {
    namespace = "pt.rhm.watchfaces.redphantom"
    compileSdk = 36

    defaultConfig {
        applicationId = "pt.rhm.watchfaces.watchfacepush.redphantom"
        minSdk = 36
        targetSdk = 36
        versionCode = 4
        versionName = "1.2.0"
    }

    signingConfigs {
        create("watchFacePush") {
            storeFile = rootProject.file(
                "${System.getProperty("user.home")}/.android/rhm-watchface-push.jks"
            )
            storePassword = watchFaceSigningProperties.getProperty(
                "rhmWatchFaceStorePassword", ""
            )
            keyAlias = "rhm-watchface-push"
            keyPassword = watchFaceSigningProperties.getProperty(
                "rhmWatchFaceKeyPassword", ""
            )
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = false
            signingConfig = signingConfigs.getByName("watchFacePush")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        buildConfig = false
    }
}
