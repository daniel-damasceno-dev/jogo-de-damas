package com.damas;

import java.util.ArrayList;
import java.util.List;

public class Tabuleiro {

    public static final int TAMANHO = 8;
    private final Peca[][] grade = new Peca[TAMANHO][TAMANHO];
    private boolean vezBranca = false; // pretas começam
    private int pecasBrancas = 12;
    private int pecasPretas  = 12;

    public Tabuleiro() {
        inicializar();
    }

    // ------------------------------------------------------------------ setup

    private void inicializar() {
        for (int l = 0; l < TAMANHO; l++)
            for (int c = 0; c < TAMANHO; c++)
                grade[l][c] = Peca.VAZIO;

        // Pretas nas linhas 0-2, brancas nas linhas 5-7
        for (int l = 0; l < 3; l++)
            for (int c = 0; c < TAMANHO; c++)
                if ((l + c) % 2 != 0) grade[l][c] = Peca.PRETA;

        for (int l = 5; l < TAMANHO; l++)
            for (int c = 0; c < TAMANHO; c++)
                if ((l + c) % 2 != 0) grade[l][c] = Peca.BRANCA;
    }

    // ---------------------------------------------------------------- getters

    public Peca getPeca(int linha, int coluna) { return grade[linha][coluna]; }
    public boolean isVezBranca()  { return vezBranca; }
    public int getPecasBrancas()  { return pecasBrancas; }
    public int getPecasPretas()   { return pecasPretas; }

    // --------------------------------------------------------- move validation

    /**
     * Retorna todos os movimentos válidos para a peça em (linha,coluna).
     * Se alguma captura existir no tabuleiro para o jogador atual,
     * apenas movimentos de captura são permitidos (obrigatoriedade de captura).
     */
    public List<Movimento> movimentosValidos(int linha, int coluna) {
        Peca peca = grade[linha][coluna];
        if (peca.isVazio()) return List.of();
        if (vezBranca && !peca.isBranca()) return List.of();
        if (!vezBranca && !peca.isPreta()) return List.of();

        List<Movimento> todos    = calcularMovimentos(linha, coluna, peca, grade);
        List<Movimento> capturas = todosCapturas(vezBranca);

        if (!capturas.isEmpty()) {
            // filtrar apenas capturas da peça em questão
            return todos.stream().filter(Movimento::temCaptura).toList();
        }
        return todos;
    }

    /** Todos os movimentos simples + captura de uma peça (sem restrição global). */
    private List<Movimento> calcularMovimentos(int l, int c, Peca peca, Peca[][] g) {
        List<Movimento> lista = new ArrayList<>();

        if (peca.isDama()) {
            adicionarMovimentosDama(l, c, peca, g, lista);
        } else {
            adicionarMovimentosSimples(l, c, peca, g, lista);
        }
        return lista;
    }

    private void adicionarMovimentosSimples(int l, int c, Peca peca, Peca[][] g, List<Movimento> lista) {
        // direções de avanço
        int[] dirs = peca.isBranca() ? new int[]{-1} : new int[]{1};

        // Movimento normal
        for (int dl : dirs) {
            for (int dc : new int[]{-1, 1}) {
                int nl = l + dl, nc = c + dc;
                if (inBounds(nl, nc) && g[nl][nc].isVazio()) {
                    lista.add(new Movimento(l, c, nl, nc));
                }
            }
        }

        // Captura (pode ser em ambas as direções)
        for (int dl : new int[]{-1, 1}) {
            for (int dc : new int[]{-1, 1}) {
                int ml = l + dl, mc = c + dc;   // meio (adversário)
                int nl = l + 2 * dl, nc = c + 2 * dc; // destino
                if (inBounds(nl, nc) && !g[ml][mc].isVazio()
                        && isAdversario(peca, g[ml][mc]) && g[nl][nc].isVazio()) {
                    Movimento mov = new Movimento(l, c, nl, nc);
                    mov.adicionarCaptura(ml, mc);
                    lista.add(mov);
                }
            }
        }
    }

    private void adicionarMovimentosDama(int l, int c, Peca peca, Peca[][] g, List<Movimento> lista) {
        int[][] diagonais = {{-1,-1},{-1,1},{1,-1},{1,1}};
        for (int[] d : diagonais) {
            int nl = l + d[0], nc = c + d[1];
            while (inBounds(nl, nc) && g[nl][nc].isVazio()) {
                lista.add(new Movimento(l, c, nl, nc));
                nl += d[0]; nc += d[1];
            }
            // captura
            if (inBounds(nl, nc) && isAdversario(peca, g[nl][nc])) {
                int cl = nl, cc = nc; // posição da peça capturada
                nl += d[0]; nc += d[1];
                while (inBounds(nl, nc) && g[nl][nc].isVazio()) {
                    Movimento mov = new Movimento(l, c, nl, nc);
                    mov.adicionarCaptura(cl, cc);
                    lista.add(mov);
                    nl += d[0]; nc += d[1];
                }
            }
        }
    }

    // ---------------------------------------------------------- apply move

    /**
     * Aplica o movimento e troca de vez.
     * Retorna true se houve captura múltipla disponível (não usado aqui, mas útil).
     */
    public void aplicarMovimento(Movimento mov) {
        Peca peca = grade[mov.getLinhaOrigem()][mov.getColunaOrigem()];
        grade[mov.getLinhaOrigem()][mov.getColunaOrigem()] = Peca.VAZIO;

        for (int[] cap : mov.getCapturas()) {
            Peca capturada = grade[cap[0]][cap[1]];
            grade[cap[0]][cap[1]] = Peca.VAZIO;
            if (capturada.isBranca()) pecasBrancas--;
            else pecasPretas--;
        }

        grade[mov.getLinhaDestino()][mov.getColunaDestino()] = peca;

        // promoção a dama
        if (peca == Peca.BRANCA && mov.getLinhaDestino() == 0)
            grade[mov.getLinhaDestino()][mov.getColunaDestino()] = Peca.DAMA_BRANCA;
        if (peca == Peca.PRETA && mov.getLinhaDestino() == TAMANHO - 1)
            grade[mov.getLinhaDestino()][mov.getColunaDestino()] = Peca.DAMA_PRETA;

        vezBranca = !vezBranca;
    }

    // ------------------------------------------------------- game state helpers

    /** Verifica se o jogador atual não tem movimentos: derrota. */
    public boolean semMovimentos(boolean branca) {
        for (int l = 0; l < TAMANHO; l++)
            for (int c = 0; c < TAMANHO; c++) {
                Peca p = grade[l][c];
                if (branca && p.isBranca() || !branca && p.isPreta())
                    if (!calcularMovimentos(l, c, p, grade).isEmpty()) return false;
            }
        return true;
    }

    public boolean jogoAcabou() {
        return pecasBrancas == 0 || pecasPretas == 0
                || semMovimentos(vezBranca);
    }

    public String vencedor() {
        if (pecasBrancas == 0 || semMovimentos(true))  return "Pretas vencem!";
        if (pecasPretas  == 0 || semMovimentos(false)) return "Brancas vencem!";
        return "Empate";
    }

    // ------------------------------------------------------- private helpers

    private List<Movimento> todosCapturas(boolean branca) {
        List<Movimento> lista = new ArrayList<>();
        for (int l = 0; l < TAMANHO; l++)
            for (int c = 0; c < TAMANHO; c++) {
                Peca p = grade[l][c];
                if (branca && p.isBranca() || !branca && p.isPreta()) {
                    calcularMovimentos(l, c, p, grade).stream()
                            .filter(Movimento::temCaptura)
                            .forEach(lista::add);
                }
            }
        return lista;
    }

    private boolean isAdversario(Peca minha, Peca outra) {
        return (minha.isBranca() && outra.isPreta())
                || (minha.isPreta() && outra.isBranca());
    }

    private boolean inBounds(int l, int c) {
        return l >= 0 && l < TAMANHO && c >= 0 && c < TAMANHO;
    }
}
