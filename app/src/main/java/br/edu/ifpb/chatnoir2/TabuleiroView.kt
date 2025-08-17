package br.edu.ifpb.chatnoir2

import Partida
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun TabuleiroView() {
    val partida = remember { mutableStateOf(Partida()) }

    // cria um snapshot do tabuleiro que Compose observa
    val tabuleiroState = remember { mutableStateListOf<Celula>() }

    // Inicializa o snapshot
    LaunchedEffect(Unit) {
        tabuleiroState.clear()
        partida.value.tabuleiro.celulas.forEach { linha ->
            linha.forEach { celula ->
                tabuleiroState.add(celula)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (i in 0 until partida.value.tabuleiro.tamanho) {
            Row {
                for (j in 0 until partida.value.tabuleiro.tamanho) {
                    val celula = partida.value.tabuleiro.celulas[i][j]
                    Button(
                        onClick = {
                            partida.value.jogadaJogador(i, j)
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .padding(1.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when (celula.estado) {
                                EstadoCelula.VAZIA -> Color.Green
                                EstadoCelula.BLOQUEADA -> Color.DarkGray
                                EstadoCelula.GATO -> Color.Magenta
                            }
                        )
                    ) {}
                }
            }
        }

        val vencedor = partida.value.vencedor()
        if (vencedor != null) {
            Text(
                text = "Vencedor: $vencedor",
                color = Color.Red,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
        LaunchedEffect(vencedor) {
            if (vencedor != null) {
                kotlinx.coroutines.delay(1500)
                partida.value = Partida() // reinicia o jogo
            }
        }
    }
}
