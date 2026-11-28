package gui;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JOptionPane;

import dados.Persistencia;
import logica.JogoMultiplayer;
import modelo.Carta;
import modelo.Central;
import modelo.PartidaMultiplayer;
import modelo.Resultado;
import modelo.Usuario;

public class TelaJogo1v1v1 extends TelaJogoGrande {

	private static final long serialVersionUID = 1L;

	private JogoMultiplayer game = new JogoMultiplayer(3);

	private Persistencia persistencia = new Persistencia();
	private List<Usuario> jogadoresSala;
	private int valorAposta;

	public TelaJogo1v1v1() {
		this(null, 0);
	}

	public TelaJogo1v1v1(List<Usuario> jogadoresSala, int valorAposta) {
		super("Partida 1v1v1", 890, 690, 874, 598, 0, 0, 602, 60);
		this.jogadoresSala = jogadoresSala;
		this.valorAposta = Math.max(0, valorAposta);
		adicionarImagemFundo("/tela1v1v1.png", -8, 0, 900, 602, false);
		game.iniciar();
		desenharCartas();
		if (game.isFim()) {
			encerrarPartidaMultiplayer();
		}
		setVisible(true);
	}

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

	private void encerrarPartidaMultiplayer() {
		if (!botaoPuxar.isEnabled() && !botaoFicar.isEnabled()) {
			return;
		}

		botaoPuxar.setEnabled(false);
		botaoFicar.setEnabled(false);
		botaoRevanche.setEnabled(true);

		resultado.setText(game.resultado(0));

		if (jogadoresSala == null || jogadoresSala.isEmpty()) {
			return;
		}

		Central central = persistencia.carregarCentral();
		List<Usuario> participantesAtualizados = new ArrayList<>();

		for (Usuario u : jogadoresSala) {
			Usuario atualizado = central.buscarPorId(u.getId());
			if (atualizado == null) {
				atualizado = u;
				central.adicionarUsuario(atualizado);
			}
			participantesAtualizados.add(atualizado);
		}

		String dataHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
		int apostaEfetiva = Math.max(0, valorAposta);

		PartidaMultiplayer partida = new PartidaMultiplayer(
				central.getProximoIdPartidaMultiplayer(),
				dataHora,
				apostaEfetiva,
				participantesAtualizados
		);

		int qtd = Math.min(game.getQtdJogadores(), participantesAtualizados.size());

		for (int i = 0; i < qtd; i++) {
			Usuario jogador = participantesAtualizados.get(i);
			int pontos = game.getMao(i).totalDePontosAtual();
			String resTexto = game.resultado(i);

			partida.registrarPontuacao(jogador.getId(), pontos);

			if (resTexto.equalsIgnoreCase("Você Ganhou!")) {
				jogador.registrar(Resultado.VITORIA);
				jogador.adicionarFichas(apostaEfetiva);
				partida.adicionarVencedor(jogador.getId());
			} else if (resTexto.equalsIgnoreCase("Empate")) {
				jogador.registrar(Resultado.EMPATE);
			} else {
				jogador.registrar(Resultado.DERROTA);
				int perdaReal = Math.min(apostaEfetiva, Math.max(0, jogador.getFichas()));
				if (perdaReal > 0) {
					jogador.removerFichas(perdaReal);
				}
			}
		}

		central.adicionarPartidaMultiplayer(partida);
		persistencia.salvarCentral(central);

		this.jogadoresSala = participantesAtualizados;
	}

	private void desenharCartas() {
		painelJogo.removeAll();
		painelJogo.add(resultado);

		desenharMonte(387, 40);

		JLabel esq1 = criarLabelCartaGirada(VERSO, true);
		esq1.setBounds(60, 185, 154, 110);
		painelJogo.add(esq1);

		JLabel esq2 = criarLabelCartaGirada(game.getMao(1).getCarta(1).getDiretorio(), true);
		esq2.setBounds(60, 305, 154, 110);
		painelJogo.add(esq2);

		JLabel dir1 = criarLabelCartaGirada(game.getMao(2).getCarta(1).getDiretorio(), false);
		dir1.setBounds(660, 185, 154, 110);
		painelJogo.add(dir1);

		JLabel dir2 = criarLabelCartaGirada(VERSO, false);
		dir2.setBounds(660, 305, 154, 110);
		painelJogo.add(dir2);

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