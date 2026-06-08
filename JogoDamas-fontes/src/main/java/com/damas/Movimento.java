package com.damas;

import java.util.ArrayList;
import java.util.List;

public class Movimento {
    private final int linhaOrigem;
    private final int colunaOrigem;
    private final int linhaDestino;
    private final int colunaDestino;
    private final List<int[]> capturas; // posições capturadas [linha, coluna]

    public Movimento(int linhaOrigem, int colunaOrigem, int linhaDestino, int colunaDestino) {
        this.linhaOrigem = linhaOrigem;
        this.colunaOrigem = colunaOrigem;
        this.linhaDestino = linhaDestino;
        this.colunaDestino = colunaDestino;
        this.capturas = new ArrayList<>();
    }

    public void adicionarCaptura(int linha, int coluna) {
        capturas.add(new int[]{linha, coluna});
    }

    public boolean temCaptura() {
        return !capturas.isEmpty();
    }

    public int getLinhaOrigem()   { return linhaOrigem; }
    public int getColunaOrigem()  { return colunaOrigem; }
    public int getLinhaDestino()  { return linhaDestino; }
    public int getColunaDestino() { return colunaDestino; }
    public List<int[]> getCapturas() { return capturas; }
}
