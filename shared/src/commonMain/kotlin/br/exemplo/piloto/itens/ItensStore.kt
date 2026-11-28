package br.exemplo.piloto.itens

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Estados da tela Itens: principal (Conteudo), vazio, carregando e erro. */
sealed interface ItensEstado {
    data object Carregando : ItensEstado
    data object Vazio : ItensEstado
    data object Erro : ItensEstado
    data class Conteudo(val itens: List<Item>) : ItensEstado
}

sealed interface ItensIntencao {
    data object Carregar : ItensIntencao
    data object TentarDeNovo : ItensIntencao
}

/** Fluxo de dados unidirecional (MVI): intenções entram, estado sai. */
class ItensStore(
    private val repositorio: ItensRepositorio,
    private val escopo: CoroutineScope,
) {
    private val _estado = MutableStateFlow<ItensEstado>(ItensEstado.Carregando)
    val estado: StateFlow<ItensEstado> = _estado.asStateFlow()

    fun enviar(intencao: ItensIntencao) {
        when (intencao) {
            ItensIntencao.Carregar, ItensIntencao.TentarDeNovo -> carregar()
        }
    }

    private fun carregar() {
        _estado.value = ItensEstado.Carregando
        escopo.launch {
            _estado.value = try {
                val itens = repositorio.listar().sortedBy { it.nome.lowercase() }
                if (itens.isEmpty()) ItensEstado.Vazio else ItensEstado.Conteudo(itens)
            } catch (e: FalhaAoCarregar) {
                ItensEstado.Erro
            }
        }
    }
}
