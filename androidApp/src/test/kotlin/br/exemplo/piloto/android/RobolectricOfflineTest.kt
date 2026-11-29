package br.exemplo.piloto.android

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.plugins.DefaultSdkProvider
import org.robolectric.plugins.LegacyDependencyResolver
import java.io.File

/**
 * Os testes com Robolectric não podem baixar o android-all na hora do teste (issue #24):
 * os jars vêm de dependências do Gradle, copiadas para robolectric.dependency.dir.
 */
class RobolectricOfflineTest {
    @Test
    fun robolectricRodaEmModoOffline() {
        assertEquals("true", System.getProperty("robolectric.offline"))
    }

    @Test
    fun jaresUsadosPelasCapturasVemDaPastaPreparadaPeloGradle() {
        val pasta = System.getProperty("robolectric.dependency.dir")
        assertTrue("robolectric.dependency.dir não definido", !pasta.isNullOrBlank())

        // O próprio Robolectric diz quais jars exige: se a versão mudar sem atualizar o Gradle, falha aqui.
        val sdks = DefaultSdkProvider(LegacyDependencyResolver(System.getProperties())).sdks
        // Ele roda os testes no SDK do @Config e lê os recursos do app com o mais novo que suporta.
        val necessarios = listOf(
            sdks.single { it.apiLevel == SDK_DAS_CAPTURAS },
            sdks.filter { it.isSupported }.maxBy { it.apiLevel },
        )

        necessarios.forEach { sdk ->
            val jar = sdk.jarPath.toFile().canonicalFile
            assertEquals(File(pasta!!).canonicalFile, jar.parentFile)
            assertTrue("jar ausente: $jar", jar.isFile)
        }
    }

    private companion object {
        /** Mesmo SDK do @Config de ItensTelaCapturaTest. */
        const val SDK_DAS_CAPTURAS = 34
    }
}
