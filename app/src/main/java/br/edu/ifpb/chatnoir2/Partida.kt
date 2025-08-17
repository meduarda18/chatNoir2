import br.edu.ifpb.chatnoir2.EstadoCelula
import br.edu.ifpb.chatnoir2.Tabuleiro
import br.edu.ifpb.chatnoir2.TipoJogador
import br.edu.ifpb.chatnoir2.VezJogador

class Partida {
    val tabuleiro = Tabuleiro()
    var vez = VezJogador.VEZ_JOGADOR
    var gatoLinha = tabuleiro.tamanho / 2
    var gatoColuna = tabuleiro.tamanho / 2

    fun jogadaJogador(linha: Int, coluna: Int) {
        if (vez == VezJogador.VEZ_JOGADOR &&
            tabuleiro.celulas[linha][coluna].estado == EstadoCelula.VAZIA
        ) {
            tabuleiro.bloquearCelula(linha, coluna)
            vez = VezJogador.VEZ_GATO
            jogadaGato()
        }
    }

    fun jogadaGato() {
        val direcoes = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
        val movs = direcoes.map { (dx, dy) -> gatoLinha + dx to gatoColuna + dy }
            .filter { (l, c) ->
                l in 0 until tabuleiro.tamanho &&
                        c in 0 until tabuleiro.tamanho &&
                        tabuleiro.celulas[l][c].estado == EstadoCelula.VAZIA
            }

        if (movs.isNotEmpty()) {
            val (l, c) = movs.random()
            tabuleiro.celulas[gatoLinha][gatoColuna].estado = EstadoCelula.VAZIA
            gatoLinha = l
            gatoColuna = c
            tabuleiro.celulas[gatoLinha][gatoColuna].estado = EstadoCelula.GATO
        }
        vez = VezJogador.VEZ_JOGADOR
    }

    fun terminou(): Boolean {
        return gatoLinha == 0 || gatoLinha == tabuleiro.tamanho - 1 ||
                gatoColuna == 0 || gatoColuna == tabuleiro.tamanho - 1 ||
                movimentosGato().isEmpty()
    }

    private fun movimentosGato(): List<Pair<Int, Int>> {
        val direcoes = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
        return direcoes.map { (dx, dy) -> gatoLinha + dx to gatoColuna + dy }
            .filter { (l, c) ->
                l in 0 until tabuleiro.tamanho &&
                        c in 0 until tabuleiro.tamanho &&
                        tabuleiro.celulas[l][c].estado == EstadoCelula.VAZIA
            }
    }

    private fun minimax(profundidade: Int, maximizando: Boolean): Int {
        if(terminou()) {
            return when(vencedor()) {
                TipoJogador.GATO -> 10 - profundidade
                TipoJogador.JOGADOR -> profundidade - 10
                else -> 0
            }
        }

        val movimentos = movimentosGato()
        if (movimentos.isEmpty()) return 0

        if (maximizando){
            var melhor = Int.MIN_VALUE
            for ((l, c) in movimentos) {
                tabuleiro.celulas[gatoLinha][gatoColuna].estado = EstadoCelula.VAZIA
                tabuleiro.celulas[l][c].estado = EstadoCelula.GATO
                val score = minimax(profundidade + 1, false)
                tabuleiro.celulas[l][c].estado = EstadoCelula.VAZIA
                tabuleiro.celulas[gatoLinha][gatoColuna].estado = EstadoCelula.GATO
                melhor = maxOf(melhor, score)
            }
            return melhor
        } else {
            var pior = Int.MAX_VALUE
            for (i in 0 until tabuleiro.tamanho) {
                for (j in 0 until tabuleiro.tamanho) {
                    if (tabuleiro.celulas[i][j].estado == EstadoCelula.VAZIA) {
                        tabuleiro.celulas[i][j].estado = EstadoCelula.BLOQUEADA
                        val score = minimax(profundidade + 1, true)
                        tabuleiro.celulas[i][j].estado = EstadoCelula.VAZIA
                        pior = minOf(pior, score)
                    }
                }
            }
            return pior
        }
    }

    fun vencedor(): TipoJogador? {
        if (!terminou()) return null
        return if (gatoLinha == 0 || gatoLinha == tabuleiro.tamanho - 1 ||
            gatoColuna == 0 || gatoColuna == tabuleiro.tamanho - 1)
            TipoJogador.GATO
        else
            TipoJogador.JOGADOR
    }
}