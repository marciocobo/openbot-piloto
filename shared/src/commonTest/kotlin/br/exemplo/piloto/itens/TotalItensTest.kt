package br.exemplo.piloto.itens

import kotlin.test.Test
import kotlin.test.assertEquals

class TotalItensTest {
    /** Um item fictício para cada quantidade informada. */
    private fun lista(vararg quantidades: Int) =
        quantidades.mapIndexed { i, quantidade -> Item(id = "$i", nome = "Item $i", quantidade = quantidade) }

    private fun conferir(itens: List<Item>, texto: String, rotulo: String) {
        val total = itens.total()
        assertEquals(texto, total.texto)
        assertEquals(rotulo, total.rotulo)
    }

    @Test
    fun contaOsItensESomaAsQuantidades() =
        assertEquals(TotalItens(itens = 3, unidades = 6), ItensExemplo.itens.total())

    @Test
    fun exemploDaIssueNoPlural() =
        conferir(ItensExemplo.itens, "3 itens · 6 unidades", "3 itens, 6 unidades")

    @Test
    fun umItemFicaNoSingular() =
        conferir(lista(2), "1 item · 2 unidades", "1 item, 2 unidades")

    @Test
    fun umaUnidadeFicaNoSingular() =
        conferir(lista(1, 0), "2 itens · 1 unidade", "2 itens, 1 unidade")

    @Test
    fun zeroUnidadesFicaNoPlural() =
        conferir(lista(0), "1 item · 0 unidades", "1 item, 0 unidades")

    @Test
    fun numeroGrandeNaoTemSeparadorDeMilhar() =
        conferir(lista(1000, 200), "2 itens · 1200 unidades", "2 itens, 1200 unidades")

    @Test
    fun singularValeSoParaONumeroUm() =
        conferir(lista(*IntArray(11) { 1 }), "11 itens · 11 unidades", "11 itens, 11 unidades")

    @Test
    fun separadorEOPontoMedioComEspacoDosDoisLados() =
        assertEquals(listOf("3 itens ", " 6 unidades"), ItensExemplo.itens.total().texto.split('·'))
}
