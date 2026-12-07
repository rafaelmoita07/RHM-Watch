import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val rhmLocalProperties = Properties()
val rhmLocalPropertiesFile = rootProject.file("local.properties")
if (rhmLocalPropertiesFile.isFile) {
    rhmLocalPropertiesFile.inputStream().use { input ->
        rhmLocalProperties.load(input)
    }
}
val redPhantomToken = rhmLocalProperties.getProperty("rhmRedPhantomValidationToken", "")
    .replace("\\", "\\\\")
    .replace("\"", "\\\"")

val additionalWatchFaceTokens = mapOf(
    "TOKEN_CARBONRACE" to "rhmCarbonRaceValidationToken",
    "TOKEN_ROYALGOLD" to "rhmRoyalGoldValidationToken",
    "TOKEN_MARINEBLUE" to "rhmMarineBlueValidationToken",
    "TOKEN_FORESTGREEN" to "rhmForestGreenValidationToken",
    "TOKEN_TITANIUMPRO" to "rhmTitaniumProValidationToken",
    "TOKEN_PULSERUNNER" to "rhmPulseRunnerValidationToken",
    "TOKEN_MIDNIGHTCLASSIC" to "rhmMidnightClassicValidationToken",
    "TOKEN_PURETIME" to "rhmPureTimeValidationToken",
    "TOKEN_MONOLINE" to "rhmMonoLineValidationToken",
    "TOKEN_CYBERBLUE" to "rhmCyberBlueValidationToken",
    "TOKEN_AURORA" to "rhmAuroraValidationToken",
    "TOKEN_DIAMONDBLACK" to "rhmDiamondBlackValidationToken",
    "TOKEN_FIELDOPS" to "rhmFieldOpsValidationToken",
    "TOKEN_NEONGRID" to "rhmNeonGridValidationToken",
    "TOKEN_TACTICALPRO" to "rhmTacticalProValidationToken"
).mapValues { (_, propertyName) ->
    rhmLocalProperties.getProperty(propertyName, "")
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
}

android {
    namespace = "pt.rhm.watchfaces"
    compileSdk = 36

    defaultConfig {
        applicationId = "pt.rhm.watchfaces"
        minSdk = 26
        targetSdk = 36
        versionCode = 6
        versionName = "0.6.0"

        buildConfigField(
            "String",
            "RED_PHANTOM_VALIDATION_TOKEN",
            "\"$redPhantomToken\""
        )
        additionalWatchFaceTokens.forEach { (fieldName, token) ->
            buildConfigField("String", fieldName, "\"$token\"")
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
        buildConfig = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.03.00"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("com.google.android.gms:play-services-wearable:20.0.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
