package br.exemplo.piloto.itens

import kotlinx.serialization.Serializable

@Serializable
data class Item(
    val id: String,
    val nome: String,
    val quantidade: Int,
)
