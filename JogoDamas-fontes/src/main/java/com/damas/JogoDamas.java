package com.damas;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class JogoDamas extends JFrame {

    private Tabuleiro tabuleiro;
    private TabuleiroPanel painelTabuleiro;
    private JLabel statusLabel;
    private JLabel placarLabel;

    public JogoDamas() {
        super("Jogo de Damas");
        configurarJanela();
        iniciarJogo();
        setVisible(true);
    }

    private void configurarJanela() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        // Painel de topo (status + placar)
        JPanel topo = new JPanel(new BorderLayout(10, 0));
        topo.setBackground(new Color(0x1A1A2E));
        topo.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        statusLabel = new JLabel("⬛ Pretas jogam", SwingConstants.LEFT);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        statusLabel.setForeground(new Color(0xE8E8E8));

        placarLabel = new JLabel("⬛ Pretas: 12   |   Brancas: 12 ⬜", SwingConstants.RIGHT);
        placarLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        placarLabel.setForeground(new Color(0xB0B0B0));

        topo.add(statusLabel, BorderLayout.WEST);
        topo.add(placarLabel, BorderLayout.EAST);

        // Painel de rodapé (botão reiniciar)
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        rodape.setBackground(new Color(0x1A1A2E));

        JButton btnNovo = criarBotao("🔄  Nova Partida");
        btnNovo.addActionListener(e -> reiniciar());

        JButton btnRegras = criarBotao("📖  Regras");
        btnRegras.addActionListener(e -> mostrarRegras());

        rodape.add(btnNovo);
        rodape.add(btnRegras);

        // Layout principal
        setLayout(new BorderLayout());
        add(topo, BorderLayout.NORTH);
        add(rodape, BorderLayout.SOUTH);
    }

    private void iniciarJogo() {
        tabuleiro = new Tabuleiro();
        painelTabuleiro = new TabuleiroPanel(tabuleiro, statusLabel, placarLabel);

        // Remover tabuleiro anterior se existir
        for (Component c : getContentPane().getComponents())
            if (c instanceof TabuleiroPanel) remove(c);

        add(painelTabuleiro, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    private void reiniciar() {
        getContentPane().remove(painelTabuleiro);
        iniciarJogo();
        statusLabel.setText("⬛ Pretas jogam");
        placarLabel.setText("⬛ Pretas: 12   |   Brancas: 12 ⬜");
    }

    private JButton criarBotao(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(new Color(0x16213E));
        btn.setForeground(new Color(0xE0E0E0));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x0F3460), 1),
                BorderFactory.createEmptyBorder(6, 18, 6, 18)));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(0x0F3460));
            }
            @Override public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(0x16213E));
            }
        });
        return btn;
    }

    private void mostrarRegras() {
        String regras = """
                🎯 REGRAS DO JOGO DE DAMAS
                
                • O tabuleiro é 8×8. Cada jogador começa com 12 peças.
                • As pretas sempre jogam primeiro.
                • As peças movem-se apenas na diagonal, para frente.
                
                📌 CAPTURA:
                • Se uma peça adversária estiver adjacente e a casa atrás estiver vazia,
                  é obrigatório capturar (saltar por cima).
                • A captura é OBRIGATÓRIA quando disponível.
                
                👑 DAMA:
                • Ao atingir a última fileira adversária, a peça vira DAMA.
                • A dama move-se em qualquer direção diagonal (várias casas).
                
                🏆 FIM DE JOGO:
                • Vence quem eliminar todas as peças adversárias
                  ou deixá-las sem movimentos possíveis.
                """;
        JOptionPane.showMessageDialog(this, regras, "Regras do Jogo",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new JogoDamas();
        });
    }
}
