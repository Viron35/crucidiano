plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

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

    buildTypes {
        release { // esce senza firma: la mette GitHub Actions, con la chiave nei segreti
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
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
