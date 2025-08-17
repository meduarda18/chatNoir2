package br.edu.ifpb.chatnoir2

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue

data class Celula(
    val linha: Int,
    val coluna: Int,
    var estadoInicial: EstadoCelula = EstadoCelula.VAZIA
) {
    var estado by mutableStateOf(estadoInicial)
}
