import br.edu.ifpb.chatnoir2.EstadoCelula
import br.edu.ifpb.chatnoir2.Tabuleiro
import br.edu.ifpb.chatnoir2.TipoJogador
import br.edu.ifpb.chatnoir2.VezJogador

class Partida {
    val tabuleiro = Tabuleiro()
    var vez = VezJogador.VEZ_JOGADOR
    var gatoLinha = tabuleiro.tamanho / 2
    var gatoColuna = tabuleiro.tamanho / 2

    val bloqueadas = mutableSetOf<Pair<Int, Int>>()

    var fimDeJogo = false
        private set
    var vencedor: TipoJogador? = null
        private set

    private val MAX_DEPTH = 3 // limite da recursão para não travar

    fun jogadaJogador(linha: Int, coluna: Int) {
        if (fimDeJogo) return

        if (vez == VezJogador.VEZ_JOGADOR &&
            tabuleiro.celulas[linha][coluna].estado == EstadoCelula.VAZIA
        ) {
            tabuleiro.bloquearCelula(linha, coluna)
            bloqueadas.add(linha to coluna)
            vez = VezJogador.VEZ_GATO
            jogadaGato()
        }
    }

    fun jogadaGato() {
        if (fimDeJogo) return

        var melhorScore = Int.MIN_VALUE
        var melhorMovimento: Pair<Int, Int>? = null

        for ((l, c) in movimentosGato()) {
            val oldLinha = gatoLinha
            val oldColuna = gatoColuna

            tabuleiro.celulas[gatoLinha][gatoColuna].estado = EstadoCelula.VAZIA
            gatoLinha = l
            gatoColuna = c
            tabuleiro.celulas[l][c].estado = EstadoCelula.GATO

            val score = minimax(0, false)

            // desfaz
            tabuleiro.celulas[l][c].estado = EstadoCelula.VAZIA
            gatoLinha = oldLinha
            gatoColuna = oldColuna
            tabuleiro.celulas[gatoLinha][gatoColuna].estado = EstadoCelula.GATO

            if (score > melhorScore) {
                melhorScore = score
                melhorMovimento = l to c
            }
        }

        if (melhorMovimento != null) {
            tabuleiro.celulas[gatoLinha][gatoColuna].estado = EstadoCelula.VAZIA
            gatoLinha = melhorMovimento.first
            gatoColuna = melhorMovimento.second
            tabuleiro.celulas[gatoLinha][gatoColuna].estado = EstadoCelula.GATO

            if (naBorda(melhorMovimento)) {
                fimDeJogo = true
                vencedor = TipoJogador.GATO
                println("Gato venceu! Chegou à borda.")
            } else {
                vez = VezJogador.VEZ_JOGADOR
            }
        } else {
            fimDeJogo = true
            vencedor = TipoJogador.JOGADOR
            println("Jogador venceu! Gato cercado.")
        }
    }

    // ---------- FUNÇÕES DO MINIMAX ----------

    private fun avaliarEstado(): Int {
        // Distância mínima até a borda
        val distBorda = minOf(
            gatoLinha, gatoColuna,
            tabuleiro.tamanho - 1 - gatoLinha,
            tabuleiro.tamanho - 1 - gatoColuna
        )

        val movimentos = movimentosGato().size

        // Quanto menor a distância e mais movimentos -> melhor pro gato
        return (10 - distBorda) + movimentos
    }

    private fun minimax(profundidade: Int, maximizando: Boolean): Int {
        if (terminou() || profundidade == MAX_DEPTH) {
            return when {
                terminou() -> {
                    when (vencedor()) {
                        TipoJogador.GATO -> 100 - profundidade
                        TipoJogador.JOGADOR -> profundidade - 100
                        else -> 0
                    }
                }
                else -> avaliarEstado()
            }
        }

        val movimentos = movimentosGato()
        if (movimentos.isEmpty()) return -100

        if (maximizando) {
            var melhor = Int.MIN_VALUE
            for ((l, c) in movimentos) {
                val oldLinha = gatoLinha
                val oldColuna = gatoColuna

                tabuleiro.celulas[gatoLinha][gatoColuna].estado = EstadoCelula.VAZIA
                gatoLinha = l
                gatoColuna = c
                tabuleiro.celulas[l][c].estado = EstadoCelula.GATO

                val score = minimax(profundidade + 1, false)

                // desfaz
                tabuleiro.celulas[l][c].estado = EstadoCelula.VAZIA
                gatoLinha = oldLinha
                gatoColuna = oldColuna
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

    fun terminou(): Boolean {
        return gatoLinha == 0 || gatoLinha == tabuleiro.tamanho - 1 ||
                gatoColuna == 0 || gatoColuna == tabuleiro.tamanho - 1 ||
                movimentosGato().isEmpty()
    }

    fun vencedor(): TipoJogador? {
        if (!terminou()) return null
        return if (naBorda(gatoLinha to gatoColuna))
            TipoJogador.GATO
        else
            TipoJogador.JOGADOR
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

    fun naBorda(pos: Pair<Int, Int>): Boolean {
        val (x, y) = pos
        return x == 0 || y == 0 || x == tabuleiro.tamanho - 1 || y == tabuleiro.tamanho - 1
    }
}
