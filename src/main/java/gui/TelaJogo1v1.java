package gui;

import modelo.Carta;
import logica.JogoMultiplayer;

import javax.swing.*;

public class TelaJogo1v1 extends TelaJogoSimples {

	private static final long serialVersionUID = 1L;

	private JogoMultiplayer game = new JogoMultiplayer(2);

	public TelaJogo1v1() {
		super("Partida 1v1");
		ToolTipManager.sharedInstance().setInitialDelay(200);
		game.iniciar();
		atualizarMesa();
		setVisible(true);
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

	private void atualizarMesa() {
		painelJogo.removeAll();
		painelJogo.add(resultado);

		// adversário (jogador 1 no topo)
		Carta[] deckAdv = game.getMao(1).getBaralho();
		for (int i = 0; i < game.getMao(1).getQtdCartas(); i++) {
			Carta c = deckAdv[i];
			if (c != null) {
				String caminho = (i == 0) ? VERSO : c.getDiretorio();
				JLabel carta = criarLabelCarta(caminho);
				carta.setBounds(120 * i, 0, 110, 154);
				painelJogo.add(carta);
			}
		}

		// jogador local (jogador 0 embaixo)
		Carta[] deckP = game.getMao(0).getBaralho();
		for (int i = 0; i < game.getMao(0).getQtdCartas(); i++) {
			Carta c = deckP[i];
			if (c != null) {
				boolean virada = (i == 0);
				String caminho = virada ? VERSO : c.getDiretorio();
				JLabel carta = criarLabelCarta(caminho);
				carta.setBounds(i * 120, 346, 110, 154);

				if (virada) {
					carta.setToolTipText(c + " (" + c.getValor() + " pontos)");
				}

				painelJogo.add(carta);
			}
		}

		painelJogo.revalidate();
		painelJogo.repaint();
	}

	public static void main(String[] args) {
		new TelaJogo1v1();
	}
}
