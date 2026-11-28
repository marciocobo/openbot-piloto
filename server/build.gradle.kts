import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kover)
    application
}

application {
    mainClass.set("br.exemplo.piloto.server.ApplicationKt")
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

// Testes de integração com PostgreSQL real: conjunto separado, fora da medição de cobertura (D6).
val integrationTest: SourceSet by sourceSets.creating {
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}
configurations[integrationTest.implementationConfigurationName].extendsFrom(configurations.testImplementation.get())
configurations[integrationTest.runtimeOnlyConfigurationName].extendsFrom(configurations.testRuntimeOnly.get())

dependencies {
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.serialization.json)
    implementation(libs.serialization.json)
    implementation(libs.flyway.core)
    implementation(libs.flyway.postgresql)
    implementation(libs.postgresql)
    implementation(libs.logback)

    testImplementation(kotlin("test"))
    testImplementation(libs.ktor.server.test.host)
}

val testeDeIntegracao = tasks.register<Test>("integrationTest") {
    description = "Testes com PostgreSQL real (variáveis PGHOST, PGPORT, PGDATABASE, PGUSER, PGPASSWORD)."
    group = "verification"
    testClassesDirs = integrationTest.output.classesDirs
    classpath = integrationTest.runtimeClasspath
    shouldRunAfter(tasks.test)
}

@Suppress("UNCHECKED_CAST")
val exclusoes = (rootProject.extra["exclusoesDeCobertura"] as (String) -> List<Pair<String, String>>)(project.name)

kover {
    currentProject {
        instrumentation { disabledForTestTasks.add(testeDeIntegracao.name) }
    }
    reports {
        filters {
            excludes {
                exclusoes.forEach { (tipo, padrao) ->
                    if (tipo == "pacote") packages(padrao) else classes(padrao)
                }
            }
        }
        verify {
            rule("Cobertura de linhas dos testes unitários") { minBound(90) }
        }
    }
}
