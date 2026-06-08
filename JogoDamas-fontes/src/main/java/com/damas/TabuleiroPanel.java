package com.damas;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class TabuleiroPanel extends JPanel {

    private static final int CELULA = 80;
    private static final int TAMANHO = Tabuleiro.TAMANHO;

    // Paleta de cores
    private static final Color COR_CASA_CLARA  = new Color(0xF0D9B5);
    private static final Color COR_CASA_ESCURA  = new Color(0xB58863);
    private static final Color COR_SELECIONADA  = new Color(0xF6, 0xF6, 0x69, 180);
    private static final Color COR_DESTINO      = new Color(0xCD, 0xD1, 0x6E, 200);
    private static final Color COR_CAPTURA      = new Color(0xFF, 0x6B, 0x6B, 200);
    private static final Color COR_PECA_BRANCA  = new Color(0xFFFAF0);
    private static final Color COR_PECA_PRETA   = new Color(0x2C2C2C);
    private static final Color COR_SOMBRA       = new Color(0, 0, 0, 80);
    private static final Color COR_COROA        = new Color(0xFFD700);
    private static final Color COR_BORDA_BRANCA = new Color(0xD4C4A0);
    private static final Color COR_BORDA_PRETA  = new Color(0x111111);

    private final Tabuleiro tabuleiro;
    private int linhaSel = -1, colunaSel = -1;
    private List<Movimento> movimentosDisponiveis = List.of();

    private final JLabel statusLabel;
    private final JLabel placarLabel;

    public TabuleiroPanel(Tabuleiro tabuleiro, JLabel statusLabel, JLabel placarLabel) {
        this.tabuleiro  = tabuleiro;
        this.statusLabel = statusLabel;
        this.placarLabel = placarLabel;
        setPreferredSize(new Dimension(TAMANHO * CELULA, TAMANHO * CELULA));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                tratarClique(e.getX() / CELULA, e.getY() / CELULA);
            }
        });
        atualizarStatus();
    }

    // ----------------------------------------------------------------- render

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        desenharCasas(g2);
        desenharDestaques(g2);
        desenharPecas(g2);
    }

    private void desenharCasas(Graphics2D g2) {
        for (int l = 0; l < TAMANHO; l++) {
            for (int c = 0; c < TAMANHO; c++) {
                g2.setColor((l + c) % 2 == 0 ? COR_CASA_CLARA : COR_CASA_ESCURA);
                g2.fillRect(c * CELULA, l * CELULA, CELULA, CELULA);
            }
        }
    }

    private void desenharDestaques(Graphics2D g2) {
        // peça selecionada
        if (linhaSel >= 0) {
            g2.setColor(COR_SELECIONADA);
            g2.fillRect(colunaSel * CELULA, linhaSel * CELULA, CELULA, CELULA);
        }

        // destinos possíveis
        for (Movimento m : movimentosDisponiveis) {
            boolean captura = m.temCaptura();
            g2.setColor(captura ? COR_CAPTURA : COR_DESTINO);
            int x = m.getColunaDestino() * CELULA;
            int y = m.getLinhaDestino()  * CELULA;
            g2.fillRect(x, y, CELULA, CELULA);
            // ponto central
            g2.setColor(captura
                    ? new Color(0xFF2020, true)
                    : new Color(0x5A7A00, true));
            int r = 14;
            g2.fillOval(x + CELULA/2 - r/2, y + CELULA/2 - r/2, r, r);
        }
    }

    private void desenharPecas(Graphics2D g2) {
        int pad = 10;
        for (int l = 0; l < TAMANHO; l++) {
            for (int c = 0; c < TAMANHO; c++) {
                Peca p = tabuleiro.getPeca(l, c);
                if (p.isVazio()) continue;

                int x = c * CELULA + pad;
                int y = l * CELULA + pad;
                int d = CELULA - 2 * pad;

                boolean branca = p.isBranca();

                // sombra
                g2.setColor(COR_SOMBRA);
                g2.fillOval(x + 3, y + 5, d, d);

                // corpo
                Color cor = branca ? COR_PECA_BRANCA : COR_PECA_PRETA;
                g2.setColor(cor);
                g2.fillOval(x, y, d, d);

                // gradiente interno (brilho)
                GradientPaint gp = new GradientPaint(
                        x, y, branca ? new Color(255, 255, 255, 200) : new Color(80, 80, 80, 180),
                        x + d, y + d, branca ? new Color(200, 190, 160, 80) : new Color(10, 10, 10, 80));
                g2.setPaint(gp);
                g2.fillOval(x, y, d, d);

                // borda
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(branca ? COR_BORDA_BRANCA : COR_BORDA_PRETA);
                g2.drawOval(x, y, d, d);

                // coroa para dama
                if (p.isDama()) {
                    desenharCoroa(g2, x + d / 2, y + d / 2, d / 2 - 4);
                }
            }
        }
    }

    private void desenharCoroa(Graphics2D g2, int cx, int cy, int r) {
        g2.setColor(COR_COROA);
        g2.setStroke(new BasicStroke(2.5f));
        int s = r / 2;
        // estrela simples com 4 pontas
        int[] px = {cx, cx + s, cx, cx - s};
        int[] py = {cy - s, cy, cy + s, cy};
        g2.drawPolygon(px, py, 4);
        g2.fillOval(cx - 4, cy - 4, 8, 8);
    }

    // ----------------------------------------------------------------- logic

    private void tratarClique(int coluna, int linha) {
        if (tabuleiro.jogoAcabou()) return;

        Peca clicada = tabuleiro.getPeca(linha, coluna);

        // nenhuma peça selecionada ainda
        if (linhaSel < 0) {
            if (!clicada.isVazio()) {
                List<Movimento> movs = tabuleiro.movimentosValidos(linha, coluna);
                if (!movs.isEmpty()) {
                    linhaSel = linha;
                    colunaSel = coluna;
                    movimentosDisponiveis = movs;
                }
            }
            repaint();
            return;
        }

        // tentativa de mover para destino
        for (Movimento m : movimentosDisponiveis) {
            if (m.getLinhaDestino() == linha && m.getColunaDestino() == coluna) {
                tabuleiro.aplicarMovimento(m);
                desselecionar();
                atualizarStatus();
                atualizarPlacar();

                if (tabuleiro.jogoAcabou()) {
                    mostrarFimDeJogo();
                }
                repaint();
                return;
            }
        }

        // clicou em outra peça própria → redirecionar seleção
        desselecionar();
        if (!clicada.isVazio()) {
            List<Movimento> movs = tabuleiro.movimentosValidos(linha, coluna);
            if (!movs.isEmpty()) {
                linhaSel = linha;
                colunaSel = coluna;
                movimentosDisponiveis = movs;
            }
        }
        repaint();
    }

    private void desselecionar() {
        linhaSel = -1;
        colunaSel = -1;
        movimentosDisponiveis = List.of();
    }

    private void atualizarStatus() {
        if (tabuleiro.jogoAcabou()) return;
        String vez = tabuleiro.isVezBranca() ? "⬜ Brancas jogam" : "⬛ Pretas jogam";
        statusLabel.setText(vez);
    }

    private void atualizarPlacar() {
        placarLabel.setText(
                "⬛ Pretas: " + tabuleiro.getPecasPretas()
                + "   |   Brancas: " + tabuleiro.getPecasBrancas() + " ⬜");
    }

    private void mostrarFimDeJogo() {
        String msg = tabuleiro.vencedor();
        statusLabel.setText("🏆 " + msg);
        SwingUtilities.invokeLater(() ->
            JOptionPane.showMessageDialog(this, msg, "Fim de Jogo", JOptionPane.INFORMATION_MESSAGE));
    }
}
