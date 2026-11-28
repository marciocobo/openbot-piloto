package br.exemplo.piloto

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import br.exemplo.piloto.itens.HttpItensRepositorio
import br.exemplo.piloto.itens.ItensEstado
import br.exemplo.piloto.itens.ItensExemplo
import br.exemplo.piloto.itens.ItensIntencao
import br.exemplo.piloto.itens.ItensStore
import br.exemplo.piloto.ui.ItensTela
import io.ktor.client.HttpClient
import kotlinx.coroutines.MainScope

/** Tela inicial do app iOS, ligada à API. */
fun MainViewController(baseUrl: String) = ComposeUIViewController {
    val store = remember {
        ItensStore(HttpItensRepositorio(baseUrl, HttpClient()), MainScope()).also { it.enviar(ItensIntencao.Carregar) }
    }
    val estado by store.estado.collectAsState()
    ItensTela(estado) { store.enviar(ItensIntencao.TentarDeNovo) }
}

/** Tela num estado fixo, para os testes de captura de tela do iOS. */
fun ItensTelaViewController(estado: String) = ComposeUIViewController {
    ItensTela(estadoDeExemplo(estado)) {}
}

internal fun estadoDeExemplo(nome: String): ItensEstado = when (nome) {
    "vazio" -> ItensEstado.Vazio
    "carregando" -> ItensEstado.Carregando
    "erro" -> ItensEstado.Erro
    else -> ItensEstado.Conteudo(ItensExemplo.itens)
}
