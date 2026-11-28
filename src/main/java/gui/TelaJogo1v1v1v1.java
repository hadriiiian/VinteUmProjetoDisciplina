package gui;

import java.awt.Color;
import java.awt.Rectangle;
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

public class TelaJogo1v1v1v1 extends TelaJogoGrande {

	private static final long serialVersionUID = 1L;

	private JogoMultiplayer game = new JogoMultiplayer(4);

	private Persistencia persistencia = new Persistencia();
	private List<Usuario> jogadoresSala;
	private int valorAposta;

	public TelaJogo1v1v1v1() {
		this(null, 0);
	}

	public TelaJogo1v1v1v1(List<Usuario> jogadoresSala, int valorAposta) {
		super("Partida 4 Jogadores", 897, 678, 737, 590, 72, 0, 590, 100);
		this.jogadoresSala = jogadoresSala;
		this.valorAposta = Math.max(0, valorAposta);
		adicionarImagemFundo("/tela1v1v1v1.png", 13, -59, 855, 708, true);
		game.iniciar();
		atualizarMesa(false);
		if (game.isFim()) {
			encerrarPartidaMultiplayer();
		}
		setVisible(true);
	}

	@Override
	protected Color corFundo() {
		return Cores.VERDE_ESCURO;
	}

	@Override
	protected Rectangle boundsResultado() {
		return new Rectangle(0, 364, 737, 50);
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

	private void atualizarMesa(boolean revelar) {
		painelJogo.removeAll();
		painelJogo.add(resultado);

		desenharMonte(313, 205);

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