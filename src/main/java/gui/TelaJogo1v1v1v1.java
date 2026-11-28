package gui;

import modelo.Carta;
import logica.JogoMultiplayer;

import java.awt.*;
import javax.swing.*;

public class TelaJogo1v1v1v1 extends TelaJogoGrande {

	private static final long serialVersionUID = 1L;

	private JogoMultiplayer game = new JogoMultiplayer(4);

	public TelaJogo1v1v1v1() {
		// titulo, largura, altura, painelW, painelH, painelX, painelY, rodapeY, rodapeH
		super("Partida 4 Jogadores", 897, 678, 737, 590, 72, 0, 590, 100);
		adicionarImagemFundo("/tela1v1v1v1.png", 13, -59, 855, 708, true);
		game.iniciar();
		atualizarMesa(false);
		setVisible(true);
	}

	@Override
	protected Color corFundo() {
		return new Color(32, 57, 44);
	}

	@Override
	protected Rectangle boundsResultado() {
		return new Rectangle(0, 364, 737, 50);
	}

	// --- hooks ---

	@Override
	protected void aoClicarPuxar() {
		JOptionPane.showMessageDialog(null, "WIP!", "Não implementado", JOptionPane.WARNING_MESSAGE);
	}

	@Override
	protected void aoClicarFicar() {
		JOptionPane.showMessageDialog(null, "WIP!", "Não implementado", JOptionPane.WARNING_MESSAGE);
	}

	@Override
	protected void aoClicarRevanche() {
		JOptionPane.showMessageDialog(null, "WIP!", "Não implementado", JOptionPane.WARNING_MESSAGE);
	}

	// --- renderização ---

	private void atualizarMesa(boolean revelar) {
		painelJogo.removeAll();
		painelJogo.add(resultado);

		// monte de cartas no centro da mesa
		desenharMonte(313, 205);

		// 0: embaixo, 1: esquerda, 2: em cima, 3: direita
		for (int jogador = 0; jogador < game.getQtdJogadores(); jogador++) {
			Carta[] deck = game.getMao(jogador).getBaralho();
			int qtd = game.getMao(jogador).getQtdCartas();

			for (int i = qtd - 1; i >= 0; i--) {
				String way = VERSO;
				if (i > 0 || revelar) {
					way = deck[i].getDiretorio();
				}

				int inicio = (737 - (110 + (qtd - 1) * 120)) / 2;
				int inicioLateral = 305 - (110 + (qtd - 1) * 120) / 2;
				JLabel carta;

				if (jogador == 0) {
					carta = criarLabelCarta(way);
					carta.setBounds(inicio + i * 120, 416, 110, 154);

					if (i == 0 && !revelar) {
						carta.setToolTipText("Sua carta virada: " + deck[0].toString());
					}
				} else if (jogador == 1) {
					carta = criarLabelCartaGirada(way, true);
					carta.setBounds(28, inicioLateral + i * 120, 154, 110);
				} else if (jogador == 2) {
					carta = criarLabelCarta(way);
					carta.setBounds(inicio + i * 120, 20, 110, 154);
				} else {
					carta = criarLabelCartaGirada(way, false);
					carta.setBounds(555, inicioLateral + i * 120, 154, 110);
				}
				painelJogo.add(carta);
			}
		}

		painelJogo.revalidate();
		painelJogo.repaint();
	}

	private void atualizarMesa() {
		atualizarMesa(false);
	}

	public static void main(String[] args) {
		new TelaJogo1v1v1v1();
	}
}
