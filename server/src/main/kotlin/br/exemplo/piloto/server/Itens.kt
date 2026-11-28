package br.exemplo.piloto.server

import kotlinx.serialization.Serializable

@Serializable
data class ItemDto(val id: String, val nome: String, val quantidade: Int)

interface ItensRepositorio {
    fun listar(): List<ItemDto>
}

/** Regra da API: itens em ordem alfabética, sem diferenciar maiúsculas. */
class ItensServico(private val repositorio: ItensRepositorio) {
    fun listar(): List<ItemDto> = repositorio.listar().sortedBy { it.nome.lowercase() }
}
