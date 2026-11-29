package br.exemplo.piloto.android

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.plugins.DefaultSdkProvider
import org.robolectric.plugins.LegacyDependencyResolver
import java.io.File

/**
 * Os testes com Robolectric não podem baixar o android-all na hora do teste (issue #24):
 * o jar vem de uma dependência do Gradle, copiada para robolectric.dependency.dir.
 */
class RobolectricOfflineTest {
    @Test
    fun robolectricRodaEmModoOffline() {
        assertEquals("true", System.getProperty("robolectric.offline"))
    }

    @Test
    fun jarDoSdkDasCapturasVemDaPastaPreparadaPeloGradle() {
        val pasta = System.getProperty("robolectric.dependency.dir")
        assertTrue("robolectric.dependency.dir não definido", !pasta.isNullOrBlank())

        // O próprio Robolectric diz qual jar o SDK exige: se a versão mudar sem atualizar o Gradle, falha aqui.
        val sdk = DefaultSdkProvider(LegacyDependencyResolver(System.getProperties()))
            .sdks.single { it.apiLevel == SDK_DAS_CAPTURAS }
        val jar = sdk.jarPath.toFile()

        assertEquals(File(pasta!!).canonicalFile, jar.parentFile.canonicalFile)
        assertTrue("jar ausente: $jar", jar.isFile)
    }

    private companion object {
        /** Mesmo SDK do @Config de ItensTelaCapturaTest. */
        const val SDK_DAS_CAPTURAS = 34
    }
}
