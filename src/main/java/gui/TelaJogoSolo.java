package gui;

import modelo.Carta;
import logica.JogoSolo;

import javax.swing.*;

public class TelaJogoSolo extends TelaJogoSimples {

	private static final long serialVersionUID = 1L;

	private JogoSolo game = new JogoSolo();
	private int dificuldade;

	public static final int FACIL = 0;
	public static final int MEDIO = 1;
	public static final int DIFICIL = 2;

	public TelaJogoSolo(int dificuldade) {
		super("Partida");
		this.dificuldade = dificuldade;
		game.iniciar();
		atualizarMesa(false);
		setVisible(true);
	}

	// --- hooks ---

	@Override
	protected void aoClicarPuxar() {
		game.jogadorComprar();
		if (game.isEstourou()) {
			encerrarPartida();
		}
		atualizarMesa(game.isEstourou());
	}

	@Override
	protected void aoClicarFicar() {
		if (dificuldade == FACIL)
			game.turnoCpuFacil();
		else if (dificuldade == MEDIO)
			game.turnoCpuMedio();
		else if (dificuldade == DIFICIL)
			game.turnoCpuDificil();
		atualizarMesa(true);
		encerrarPartida();
	}

	@Override
	protected void aoClicarRevanche() {
		novaPartida();
	}

	// --- lógica de partida ---

	private void novaPartida() {
		game = new JogoSolo();
		game.iniciar();
		resultado.setText("");
		desbloquearBotoes();
		atualizarMesa(false);
	}

	private void encerrarPartida() {
		resultado.setText(game.resultado());
		bloquearBotoes();
	}

	// --- renderização ---

	private void atualizarMesa(boolean revelarCpu) {
		painelJogo.removeAll();
		painelJogo.add(resultado);

		Carta[] deckC = game.getC().getBaralho();
		Carta[] deckP = game.getP().getBaralho();

		// primeira carta do croupier começa virada
		String way = revelarCpu && deckC[0] != null ? deckC[0].getDiretorio() : VERSO;
		JLabel cartaEscondidaLabel = criarLabelCarta(way);
		cartaEscondidaLabel.setBounds(0, 0, 110, 154);
		painelJogo.add(cartaEscondidaLabel);

		// resto da mão do croupier
		for (int i = 1; i < deckC.length; i++) {
			Carta c = deckC[i];
			if (c != null) {
				JLabel carta = criarLabelCarta(c.getDiretorio());
				carta.setBounds(120 * i, 0, 110, 154);
				painelJogo.add(carta);
			}
		}

		// mão do jogador
		for (int i = 0; i < deckP.length; i++) {
			Carta c = deckP[i];
			if (c != null) {
				JLabel carta = criarLabelCarta(c.getDiretorio());
				carta.setBounds(i * 120, 346, 110, 154);
				painelJogo.add(carta);
			}
		}

		painelJogo.revalidate();
		painelJogo.repaint();
	}

	public static void main(String[] args) {
		new TelaJogoSolo(1);
	}
}
