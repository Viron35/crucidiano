plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// La chiave di firma esiste solo nei segreti di GitHub, che la passano con queste variabili.
val chiave = providers.environmentVariable("CRUCIDIANO_KEYSTORE").orNull

android {
    namespace = "it.crucidiano.app"
    compileSdk {
        version = release(37) { minorApiLevel = 1 } // Compose 1.13 chiede almeno 37.1
    }

    defaultConfig {
        applicationId = "it.crucidiano.app" // definitivo: cambiarlo fa perdere le partite
        minSdk = 36
        targetSdk = 37
        versionCode = 101
        versionName = "0.1.1"
    }

    signingConfigs {
        if (chiave != null) {
            create("definitiva") {
                storeFile = file(chiave)
                storePassword = providers.environmentVariable("CRUCIDIANO_PASSWORD").get()
                keyAlias = "crucidiano"
                keyPassword = storePassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.findByName("definitiva")
        }
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.systemProperty("roborazzi.test.record", "true") // le fotografie si rifanno a ogni esecuzione
                it.maxHeapSize = "2g"
                it.maxParallelForks = 2
            }
        }
    }
}

dependencies {
    implementation(project(":motori"))
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.foundation)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.datastore.preferences)
    implementation(libs.serialization.core)

    debugImplementation(libs.compose.ui.test.manifest)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
}
