package br.exemplo.piloto.server

import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals

class RotasTest {
    private class RepositorioFalso(private val itens: List<ItemDto>) : ItensRepositorio {
        override fun listar() = itens
    }

    @Test
    fun itensEmOrdemAlfabeticaSemDiferenciarMaiusculas() = testApplication {
        val repositorio = RepositorioFalso(listOf(ItemDto("2", "feijão", 3), ItemDto("1", "Arroz", 2)))
        application { modulo(ItensServico(repositorio)) }
        val resposta = client.get("/itens")
        assertEquals(HttpStatusCode.OK, resposta.status)
        assertEquals(
            """[{"id":"1","nome":"Arroz","quantidade":2},{"id":"2","nome":"feijão","quantidade":3}]""",
            resposta.bodyAsText(),
        )
    }

    @Test
    fun listaVazia() = testApplication {
        application { modulo(ItensServico(RepositorioFalso(emptyList()))) }
        assertEquals("[]", client.get("/itens").bodyAsText())
    }

    @Test
    fun saude() = testApplication {
        application { modulo(ItensServico(RepositorioFalso(emptyList()))) }
        val resposta = client.get("/saude")
        assertEquals(HttpStatusCode.OK, resposta.status)
        assertEquals("""{"situacao":"ok"}""", resposta.bodyAsText())
    }
}
