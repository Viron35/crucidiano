plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":motori"))
    testImplementation(libs.junit)
}

tasks.test {
    inputs.dir(rootDir.resolve("contenuti/parole")).withPropertyName("parole")
    inputs.files(rootDir.resolve("contenuti").listFiles { f -> f.extension == "tsv" }).withPropertyName("elenchi")
}
