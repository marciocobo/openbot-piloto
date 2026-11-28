package br.exemplo.piloto.server

import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing

/** Rotas da API, conforme openapi/openapi.yaml. */
fun Application.modulo(servico: ItensServico) {
    install(ContentNegotiation) { json() }
    routing {
        get("/saude") { call.respond(HttpStatusCode.OK, mapOf("situacao" to "ok")) }
        get("/itens") { call.respond(servico.listar()) }
    }
}
