package br.exemplo.piloto.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import br.exemplo.piloto.itens.HttpItensRepositorio
import br.exemplo.piloto.itens.ItensIntencao
import br.exemplo.piloto.itens.ItensStore
import br.exemplo.piloto.ui.ItensTela
import io.ktor.client.HttpClient

/** Ponto de entrada: só monta a tela. 10.0.2.2 é o computador visto pelo emulador. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val escopo = rememberCoroutineScope()
            val store = remember {
                ItensStore(HttpItensRepositorio("http://10.0.2.2:8080", HttpClient()), escopo)
                    .also { it.enviar(ItensIntencao.Carregar) }
            }
            val estado by store.estado.collectAsState()
            ItensTela(estado) { store.enviar(ItensIntencao.TentarDeNovo) }
        }
    }
}
