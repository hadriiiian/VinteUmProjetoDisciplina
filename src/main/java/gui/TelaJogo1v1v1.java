package gui;

import modelo.Carta;
import logica.JogoMultiplayer;

import javax.swing.*;

public class TelaJogo1v1v1 extends TelaJogoGrande {

	private static final long serialVersionUID = 1L;

	private JogoMultiplayer game = new JogoMultiplayer(3);

	public TelaJogo1v1v1() {
		// titulo, largura, altura, painelW, painelH, painelX, painelY, rodapeY, rodapeH
		super("Partida 1v1v1", 890, 690, 874, 598, 0, 0, 602, 60);
		adicionarImagemFundo("/tela1v1v1.png", -8, 0, 900, 602, false);
		game.iniciar();
		desenharCartas();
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

	private void desenharCartas() {
		painelJogo.removeAll();
		painelJogo.add(resultado);

		// monte no centro do topo
		desenharMonte(387, 40);

		// jogador 1 (esquerda): primeira virada, segunda aberta
		JLabel esq1 = criarLabelCartaGirada(VERSO, true);
		esq1.setBounds(60, 185, 154, 110);
		painelJogo.add(esq1);

		JLabel esq2 = criarLabelCartaGirada(game.getMao(1).getCarta(1).getDiretorio(), true);
		esq2.setBounds(60, 305, 154, 110);
		painelJogo.add(esq2);

		// jogador 2 (direita): primeira aberta, segunda virada
		JLabel dir1 = criarLabelCartaGirada(game.getMao(2).getCarta(1).getDiretorio(), false);
		dir1.setBounds(660, 185, 154, 110);
		painelJogo.add(dir1);

		JLabel dir2 = criarLabelCartaGirada(VERSO, false);
		dir2.setBounds(660, 305, 154, 110);
		painelJogo.add(dir2);

		// jogador local (embaixo): primeira virada com dica, segunda aberta
		JLabel virada = criarLabelCarta(VERSO);
		virada.setBounds(322, 425, 110, 154);

		Carta minhaCarta = game.getMao(0).getCarta(0);
		virada.setToolTipText(minhaCarta + " (" + minhaCarta.getValor() + " pontos)");
		painelJogo.add(virada);

		JLabel aberta = criarLabelCarta(game.getMao(0).getCarta(1).getDiretorio());
		aberta.setBounds(442, 425, 110, 154);
		painelJogo.add(aberta);

		painelJogo.revalidate();
		painelJogo.repaint();
	}

	public static void main(String[] args) {
		new TelaJogo1v1v1();
	}
}
