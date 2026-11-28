package br.exemplo.piloto.android

import androidx.test.ext.junit.runners.AndroidJUnit4
import br.exemplo.piloto.itens.ItensEstado
import br.exemplo.piloto.itens.ItensExemplo
import br.exemplo.piloto.ui.ItensTela
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Capturas da tela Itens nos quatro estados (design D12), comparadas com as referências em
 * src/test/screenshots. Gravar: gradle :androidApp:recordRoborazziDebug. Comparar: verifyRoborazziDebug.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w390dp-h844dp-xxhdpi")
class ItensTelaCapturaTest {
    private fun capturar(nome: String, estado: ItensEstado) =
        captureRoboImage("src/test/screenshots/itens_$nome.png") { ItensTela(estado) {} }

    @Test fun principal() = capturar("principal", ItensEstado.Conteudo(ItensExemplo.itens))
    @Test fun vazio() = capturar("vazio", ItensEstado.Vazio)
    @Test fun carregando() = capturar("carregando", ItensEstado.Carregando)
    @Test fun erro() = capturar("erro", ItensEstado.Erro)
}
