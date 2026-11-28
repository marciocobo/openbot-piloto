import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kover)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "br.exemplo.piloto.android"
    compileSdk = 35
    defaultConfig {
        applicationId = "br.exemplo.piloto"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.activity.compose)
    implementation(libs.ktor.client.okhttp)

    testImplementation(libs.junit)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
}

// Referências das capturas de tela versionadas no repositório (design D12).
roborazzi {
    outputDir.set(file("src/test/screenshots"))
}

@Suppress("UNCHECKED_CAST")
val exclusoes = (rootProject.extra["exclusoesDeCobertura"] as (String) -> List<Pair<String, String>>)(project.name)

kover {
    reports {
        filters {
            excludes {
                exclusoes.forEach { (tipo, padrao) ->
                    if (tipo == "pacote") packages(padrao) else classes(padrao)
                }
            }
        }
        // Sem regra do Kover aqui: hoje o módulo só tem ponto de entrada (0 linhas medidas) e o Kover
        // reprova 0 de 0. O CI verifica o mínimo de 90% com scripts/resumo-cobertura.py --verificar.
    }
}
