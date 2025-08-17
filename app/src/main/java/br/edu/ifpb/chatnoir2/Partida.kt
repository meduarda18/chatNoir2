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
        val posGato = gatoLinha to gatoColuna
        val proxPasso = melhorCaminho(posGato, bloqueadas)

        if (proxPasso != null) {
            // Atualiza posição do gato no tabuleiro
            tabuleiro.celulas[gatoLinha][gatoColuna].estado = EstadoCelula.VAZIA
            gatoLinha = proxPasso.first
            gatoColuna = proxPasso.second
            tabuleiro.celulas[gatoLinha][gatoColuna].estado = EstadoCelula.GATO
            
            
            if ((proxPasso)) {
                fimDeJogo = true
                vencedor = TipoJogador.GATO
                println("Gato venceu! Chegou à borda.")
            } else {
                vez = VezJogador.VEZ_JOGADOR
            }
        } else {
            // Gato cercado: jogador venceu
            fimDeJogo = true
            vencedor = TipoJogador.JOGADOR
            println("Jogador venceu! Gato cercado sem movimentos.")
        }
    }

    fun melhorCaminho(
        posGato: Pair<Int, Int>,
        bloqueadas: Set<Pair<Int, Int>>
    ): Pair<Int, Int>? {
        val fila = ArrayDeque<Pair<Int, Int>>()
        val visitados = Array(tabuleiro.tamanho) { BooleanArray(tabuleiro.tamanho) }
        val pais = Array(tabuleiro.tamanho) { arrayOfNulls<Pair<Int, Int>?>(tabuleiro.tamanho) }

        fila.add(posGato)
        visitados[posGato.first][posGato.second] = true

        while (fila.isNotEmpty()) {
            val atual = fila.removeFirst()

            if (naBorda(atual)) {
                // Reconstruir o caminho
                var passo = atual
                var anterior = pais[passo.first][passo.second]
                var ultimo = passo

                // Voltar até o filho direto do gato (posGato)
                while (anterior != null && anterior != posGato) {
                    ultimo = anterior
                    anterior = pais[anterior.first][anterior.second]
                }
                return ultimo // Próximo passo do gato
            }

            for (vizinho in vizinhos(atual)) {
                val (x, y) = vizinho
                if (!visitados[x][y] && vizinho !in bloqueadas) {
                    visitados[x][y] = true
                    pais[x][y] = atual
                    fila.add(vizinho)
                }
            }
        }
        return null
    }


    fun naBorda(pos: Pair<Int, Int>): Boolean {
        val (x, y) = pos
        return x == 0 || y == 0 || x == tabuleiro.tamanho - 1 || y == tabuleiro.tamanho - 1
    }

    fun vizinhos(pos: Pair<Int, Int>): List<Pair<Int, Int>> {
        val (x, y) = pos
        val direcoes = listOf(
            -1 to 0,
            1 to 0,
            0 to -1,
            0 to 1
        )
        return direcoes.map { (dx, dy) -> x + dx to y + dy }
            .filter { (nx, ny) -> nx in 0 until tabuleiro.tamanho && ny in 0 until tabuleiro.tamanho }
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