package br.exemplo.piloto.itens

import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ItensStoreTest {
    private class RepositorioFalso(var resposta: () -> List<Item>) : ItensRepositorio {
        var chamadas = 0
        override suspend fun listar(): List<Item> { chamadas++; return resposta() }
    }

    private fun item(nome: String) = Item(id = nome, nome = nome, quantidade = 1)

    @Test
    fun comecaCarregando() = runTest {
        val store = ItensStore(RepositorioFalso { emptyList() }, this)
        assertEquals(ItensEstado.Carregando, store.estado.value)
    }

    @Test
    fun listaOrdenadaPorNomeSemDiferenciarMaiusculas() = runTest {
        val store = ItensStore(RepositorioFalso { listOf(item("feijão"), item("Arroz"), item("café")) }, this)
        store.enviar(ItensIntencao.Carregar)
        advanceUntilIdle()
        assertEquals(ItensEstado.Conteudo(listOf(item("Arroz"), item("café"), item("feijão"))), store.estado.value)
    }

    @Test
    fun listaVaziaViraEstadoVazio() = runTest {
        val store = ItensStore(RepositorioFalso { emptyList() }, this)
        store.enviar(ItensIntencao.Carregar)
        advanceUntilIdle()
        assertEquals(ItensEstado.Vazio, store.estado.value)
    }

    @Test
    fun falhaViraEstadoDeErro() = runTest {
        val store = ItensStore(RepositorioFalso { throw FalhaAoCarregar("sem rede") }, this)
        store.enviar(ItensIntencao.Carregar)
        advanceUntilIdle()
        assertEquals(ItensEstado.Erro, store.estado.value)
    }

    @Test
    fun tentarDeNovoMostraCarregandoEDepoisOResultado() = runTest {
        val repositorio = RepositorioFalso { throw FalhaAoCarregar("sem rede") }
        val escopo = TestScope(StandardTestDispatcher(testScheduler))
        val store = ItensStore(repositorio, escopo)
        store.enviar(ItensIntencao.Carregar)
        advanceUntilIdle()
        repositorio.resposta = { listOf(item("Arroz")) }

        store.enviar(ItensIntencao.TentarDeNovo)
        assertEquals(ItensEstado.Carregando, store.estado.value)
        advanceUntilIdle()

        assertEquals(ItensEstado.Conteudo(listOf(item("Arroz"))), store.estado.value)
        assertEquals(2, repositorio.chamadas)
    }

    @Test
    fun exemploTemTresItensFicticios() {
        assertEquals(listOf("Arroz", "Café", "Feijão"), ItensExemplo.itens.map { it.nome })
    }
}
