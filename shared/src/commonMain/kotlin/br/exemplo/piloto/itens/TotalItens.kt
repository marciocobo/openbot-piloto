package br.exemplo.piloto.itens

/**
 * Linha do total da tela Itens (docs/telas/itens.md, "Texto do total"):
 * quantos itens há na lista carregada e a soma das quantidades.
 */
data class TotalItens(val itens: Int, val unidades: Int) {
    /** Texto visível, com ponto médio (U+00B7) entre as duas partes. */
    val texto: String get() = "$parteItens · $parteUnidades"

    /** Rótulo de leitura de tela: o mesmo conteúdo, com vírgula no lugar do ponto médio. */
    val rotulo: String get() = "$parteItens, $parteUnidades"

    private val parteItens: String get() = contar(itens, "item", "itens")
    private val parteUnidades: String get() = contar(unidades, "unidade", "unidades")

    /** Só o número 1 usa o singular; zero fica no plural. Sem separador de milhar. */
    private fun contar(numero: Int, singular: String, plural: String) =
        "$numero ${if (numero == 1) singular else plural}"
}

fun List<Item>.total(): TotalItens = TotalItens(itens = size, unidades = sumOf { it.quantidade })
