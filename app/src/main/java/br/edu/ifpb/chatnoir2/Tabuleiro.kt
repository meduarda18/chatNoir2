package br.edu.ifpb.chatnoir2

class Tabuleiro(val tamanho: Int = 11) {
    val celulas: Array<Array<Celula>> = Array(tamanho) { i ->
        Array(tamanho) { j -> Celula(i, j) }
    }

    init {
        val centro = tamanho / 2
        celulas[centro][centro].estado = EstadoCelula.GATO
        repeat(9) {
            var linha: Int
            var coluna: Int
            do {
                linha = (0 until tamanho).random()
                coluna = (0 until tamanho).random()
            } while (celulas[linha][coluna].estado != EstadoCelula.VAZIA)
            celulas[linha][coluna].estado = EstadoCelula.BLOQUEADA
        }
    }

    fun bloquearCelula(linha: Int, coluna: Int) {
        if (celulas[linha][coluna].estado == EstadoCelula.VAZIA) {
            celulas[linha][coluna].estado = EstadoCelula.BLOQUEADA
        }
    }
}
