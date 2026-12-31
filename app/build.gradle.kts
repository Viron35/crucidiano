plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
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
        versionCode = 1200
        versionName = "1.2.0"
        // Una copia che si crede vecchia, per provare l'aggiornamento sull'emulatore. Non si pubblica.
        providers.gradleProperty("versioneDiProva").orNull?.let { versionCode = 1; versionName = it }
        // Può solo leggere le versioni pubblicate (docs/CHIAVE.md). Nelle compilazioni locali è vuota.
        val chiave = providers.environmentVariable("CHIAVE_AGGIORNAMENTI").getOrElse("").trim()
        require(chiave.all { it.isLetterOrDigit() || it == '_' }) { "CHIAVE_AGGIORNAMENTI contiene caratteri estranei" }
        buildConfigField("String", "CHIAVE_AGGIORNAMENTI", "\"$chiave\"")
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
                it.maxHeapSize = "1536m"
                it.maxParallelForks = 3
            }
        }
    }
}

// La struttura di ogni versione del database resta nella repo: serve a provare le migrazioni.
ksp { arg("room.schemaLocation", "$projectDir/database") }

/** Controlla i contenuti e ne fa l'archivio dell'app. Un contenuto non valido ferma la compilazione. */
abstract class ComponiArchivio : JavaExec() {
    @get:InputFiles @get:PathSensitive(PathSensitivity.RELATIVE) abstract val contenuti: ConfigurableFileCollection
    @get:Internal abstract val cartella: DirectoryProperty
    @get:OutputDirectory abstract val uscita: DirectoryProperty

    init {
        mainClass = "it.crucidiano.strumenti.ContenutiKt"
        argumentProviders.add(CommandLineArgumentProvider { listOf(cartella, uscita).map { it.get().asFile.path } })
    }
}

val strumenti = configurations.create("strumenti") {
    attributes.attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
}

val componiArchivio = tasks.register<ComponiArchivio>("componiArchivio") {
    classpath = strumenti
    cartella = rootDir.resolve("contenuti")
    contenuti.from(fileTree(rootDir.resolve("contenuti")) { include("**/*.tsv") })
}

androidComponents.onVariants { it.sources.assets?.addGeneratedSourceDirectory(componiArchivio, ComponiArchivio::uscita) }

dependencies {
    strumenti(project(":strumenti"))
    implementation(project(":motori"))
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.foundation)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.navigation3)
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.datastore.preferences)
    implementation(libs.serialization.json)
    implementation(libs.room.runtime)
    ksp(libs.room.compiler)

    debugImplementation(libs.compose.ui.test.manifest)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
}
