package br.exemplo.piloto.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import br.exemplo.piloto.itens.Item
import br.exemplo.piloto.itens.ItensEstado
import br.exemplo.piloto.itens.TotalItens
import br.exemplo.piloto.itens.total

private val CorEsqueleto = Color(0xFFE0E0E0)
private val CorTextoSecundario = Color(0xFF616161)

/** Tela Itens nos quatro estados. Sem lógica: o estado vem do ItensStore. */
@Composable
fun ItensTela(estado: ItensEstado, aoTentarDeNovo: () -> Unit) {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Text("Itens", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(if (estado is ItensEstado.Conteudo) 4.dp else 16.dp))
                when (estado) {
                    ItensEstado.Carregando -> Esqueleto()
                    ItensEstado.Vazio -> Centro { Text("Nenhum item.", color = CorTextoSecundario) }
                    ItensEstado.Erro -> Centro {
                        Text("Não foi possível carregar os itens.")
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = aoTentarDeNovo,
                            modifier = Modifier.height(48.dp).semantics { contentDescription = "Tentar carregar os itens de novo" },
                        ) { Text("Tentar de novo") }
                    }
                    is ItensEstado.Conteudo -> {
                        Total(estado.itens.total())
                        Spacer(Modifier.height(16.dp))
                        Lista(estado.itens)
                    }
                }
            }
        }
    }
}

@Composable
private fun Total(total: TotalItens) {
    Text(
        total.texto,
        modifier = Modifier.clearAndSetSemantics { contentDescription = total.rotulo },
        style = MaterialTheme.typography.bodyMedium,
        color = CorTextoSecundario,
    )
}

@Composable
private fun Lista(itens: List<Item>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(itens, key = { it.id }) { item ->
            Row(
                modifier = Modifier.fillMaxWidth().height(56.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(item.nome, style = MaterialTheme.typography.bodyLarge)
                Text("${item.quantidade} un.", color = CorTextoSecundario)
            }
        }
    }
}

@Composable
private fun Esqueleto() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(3) {
            Box(
                Modifier.fillMaxWidth().height(56.dp)
                    .background(CorEsqueleto, RoundedCornerShape(8.dp)),
            )
        }
    }
}

@Composable
private fun Centro(conteudo: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) { conteudo() }
}
