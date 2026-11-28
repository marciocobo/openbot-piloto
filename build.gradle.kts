plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kover) apply false
    alias(libs.plugins.roborazzi) apply false
}

/**
 * Exclusões de cobertura de um módulo, lidas de config/cobertura-exclusoes.txt.
 * Cada linha: modulo | pacote ou classe | padrão | justificativa.
 */
fun exclusoesDeCobertura(modulo: String): List<Pair<String, String>> =
    rootProject.file("config/cobertura-exclusoes.txt").readLines()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith("#") }
        .map { linha -> linha.split("|").map { it.trim() } }
        .onEach { require(it.size == 4 && it[3].isNotEmpty()) { "Exclusão sem justificativa: $it" } }
        .filter { it[0] == modulo }
        .map { it[1] to it[2] }

extra["exclusoesDeCobertura"] = ::exclusoesDeCobertura
