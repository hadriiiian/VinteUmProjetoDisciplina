package gui;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;

import dados.Persistencia;
import logica.JogoMultiplayer;
import modelo.Carta;
import modelo.Central;
import modelo.PartidaMultiplayer;
import modelo.Resultado;
import modelo.Usuario;

public class TelaJogo1v1 extends TelaJogoSimples {

	private static final long serialVersionUID = 1L;

	private JogoMultiplayer game = new JogoMultiplayer(2);

	private Persistencia persistencia = new Persistencia();
	private List<Usuario> jogadoresSala;
	private int valorAposta;

	public TelaJogo1v1() {
		this(null, 0);
	}

	public TelaJogo1v1(List<Usuario> jogadoresSala, int valorAposta) {
		super("Partida 1v1");
		this.jogadoresSala = jogadoresSala;
		this.valorAposta = Math.max(0, valorAposta);
		ToolTipManager.sharedInstance().setInitialDelay(200);
		game.iniciar();
		atualizarMesa();
		if (game.isFim()) {
			encerrarPartidaMultiplayer();
		}
		setVisible(true);
	}

	@Override
	protected void aoClicarPuxar() {
		if (!game.isFim() && game.getVez() == 0) {
			game.compra(0);
			atualizarMesa();
			if (game.isFim()) {
				encerrarPartidaMultiplayer();
			}
		}
	}

	@Override
	protected void aoClicarFicar() {
		if (!game.isFim() && game.getVez() == 0) {
			game.ficar(0);
			atualizarMesa();
			if (game.isFim()) {
				encerrarPartidaMultiplayer();
			}
		}
	}

	@Override
	protected void aoClicarRevanche() {
		novaPartida();
	}

	private void novaPartida() {
		game = new JogoMultiplayer(2);
		game.iniciar();
		resultado.setText("");
		desbloquearBotoes();
		atualizarMesa();
		if (game.isFim()) {
			encerrarPartidaMultiplayer();
		}
	}

	private void encerrarPartidaMultiplayer() {
		if (!botaoPuxar.isEnabled() && !botaoFicar.isEnabled()) {
			return;
		}

		bloquearBotoes();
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

	private void atualizarMesa() {
		painelJogo.removeAll();
		painelJogo.add(resultado);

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