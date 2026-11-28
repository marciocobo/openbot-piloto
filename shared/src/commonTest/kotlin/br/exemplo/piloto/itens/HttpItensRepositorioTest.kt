package br.exemplo.piloto.itens

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class HttpItensRepositorioTest {
    private val json = headersOf(HttpHeaders.ContentType, "application/json")

    @Test
    fun leAListaDaApi() = runTest {
        var caminho = ""
        val motor = MockEngine { requisicao ->
            caminho = requisicao.url.encodedPath
            respond("""[{"id":"1","nome":"Arroz","quantidade":2}]""", HttpStatusCode.OK, json)
        }
        val itens = HttpItensRepositorio("http://api.exemplo", HttpClient(motor)).listar()
        assertEquals("/itens", caminho)
        assertEquals(listOf(Item("1", "Arroz", 2)), itens)
    }

    @Test
    fun erroDaApiViraFalhaAoCarregar() = runTest {
        val motor = MockEngine { respondError(HttpStatusCode.InternalServerError) }
        val falha = assertFailsWith<FalhaAoCarregar> { HttpItensRepositorio("http://api.exemplo", HttpClient(motor)).listar() }
        assertEquals("API respondeu 500", falha.message)
    }

    @Test
    fun semConexaoViraFalhaAoCarregar() = runTest {
        val motor = MockEngine { throw IllegalStateException("sem rede") }
        val falha = assertFailsWith<FalhaAoCarregar> { HttpItensRepositorio("http://api.exemplo", HttpClient(motor)).listar() }
        assertEquals("Sem conexão com a API", falha.message)
    }
}
