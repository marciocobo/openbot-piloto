package br.exemplo.piloto.itens

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json

interface ItensRepositorio {
    /** Lista os itens. Lança [FalhaAoCarregar] quando a API não responde com sucesso. */
    suspend fun listar(): List<Item>
}

class FalhaAoCarregar(mensagem: String, causa: Throwable? = null) : Exception(mensagem, causa)

/** Lê `GET {baseUrl}/itens` (contrato em openapi/openapi.yaml). */
class HttpItensRepositorio(
    private val baseUrl: String,
    cliente: HttpClient,
) : ItensRepositorio {
    private val cliente = cliente.config { install(ContentNegotiation) { json() } }

    override suspend fun listar(): List<Item> {
        val resposta = try {
            cliente.get("$baseUrl/itens")
        } catch (e: Exception) {
            throw FalhaAoCarregar("Sem conexão com a API", e)
        }
        if (!resposta.status.isSuccess()) throw FalhaAoCarregar("API respondeu ${resposta.status.value}")
        return resposta.body()
    }
}
