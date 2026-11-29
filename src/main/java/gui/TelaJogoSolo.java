package gui;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import dados.Persistencia;
import logica.JogoSolo;
import logica.Sessao;
import modelo.Carta;
import modelo.Central;
import modelo.Partida;
import modelo.Resultado;
import modelo.Usuario;

import javax.swing.*;

public class TelaJogoSolo extends TelaJogoSimples {

	private static final long serialVersionUID = 1L;

	private JogoSolo game = new JogoSolo();
	private Usuario usuarioLogado;
	private Persistencia persistencia = new Persistencia();
	private int dificuldade;

	public static final int FACIL = 0;
	public static final int MEDIO = 1;
	public static final int DIFICIL = 2;
	private int valorAposta;

	public TelaJogoSolo(int dificuldade) {
		this(dificuldade, null, 0);
	}

	public TelaJogoSolo(int dificuldade, Usuario usuarioLogado) {
		this(dificuldade, usuarioLogado, 0);
	}

	public TelaJogoSolo(int dificuldade, Usuario usuarioLogado, int valorAposta) {
		super("Partida");
		this.dificuldade = dificuldade;
		this.usuarioLogado = usuarioLogado;
		this.valorAposta = Math.max(0, valorAposta);
		if (usuarioLogado != null) {
			configurarModoRede(() -> {
				dispose();
				new TelaDificuldadesJogoSolo(this.usuarioLogado);
			});
		}
		game.iniciar();
		atualizarMesa(false);
		setVisible(true);
	}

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

	private void novaPartida() {
		game = new JogoSolo();
		game.iniciar();
		resultado.setText("");
		desbloquearBotoes();
		atualizarMesa(false);
	}

	private Resultado mapearResultado(String texto) {
		if (texto == null) {
			return null;
		}
		if (texto.equalsIgnoreCase("Você Ganhou!")) {
			return Resultado.VITORIA;
		}
		if (texto.equalsIgnoreCase("Empate!")) {
			return Resultado.EMPATE;
		}
		return Resultado.DERROTA;
	}

	private void encerrarPartida() {
		String textoResultado = game.resultado();
		resultado.setText(textoResultado);
		bloquearBotoes();

		if (usuarioLogado == null) {
			return;
		}

		Central central = persistencia.carregarCentral();
		Usuario jogador = central.buscarPorId(usuarioLogado.getId());
		if (jogador == null) {
			jogador = usuarioLogado;
			central.adicionarUsuario(jogador);
		}
		int pontosJogador = game.getP() != null ? game.getP().totalDePontosAtual() : 0;
		int pontosBanca = game.getC() != null ? game.getC().totalDePontosAtual() : 0;

		Resultado resEnum = mapearResultado(textoResultado);
		String dataHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yy HH:mm"));

		int apostaEfetiva = Math.max(0, valorAposta);
		int variacaoFichas = 0;

		if (resEnum == Resultado.VITORIA) {
			variacaoFichas = apostaEfetiva;
			jogador.adicionarFichas(apostaEfetiva);
		} else if (resEnum == Resultado.DERROTA) {
			int perdaReal = Math.min(apostaEfetiva, Math.max(0, jogador.getFichas()));
			variacaoFichas = -perdaReal;
			if (perdaReal > 0) {
				jogador.removerFichas(perdaReal);
			}
		}

		Partida partida = new Partida(
				central.getProximoIdPartida(),
				jogador.getId(),
				jogador.getNome(),
				dataHora,
				apostaEfetiva,
				pontosJogador,
				pontosBanca,
				resEnum,
				variacaoFichas
		);
		
		central.adicionarPartida(partida);
		if (persistencia.salvarCentral(central)) {
			this.usuarioLogado = jogador;
			if (Sessao.estaLogado()) {
				Sessao.entrar(jogador);
			}
		}
	}

	private void atualizarMesa(boolean revelarCpu) {
		painelJogo.removeAll();
		painelJogo.add(resultado);

		Carta[] deckC = game.getC().getBaralho();
		Carta[] deckP = game.getP().getBaralho();

		String way = revelarCpu && deckC[0] != null ? deckC[0].getDiretorio() : VERSO;
		JLabel cartaEscondidaLabel = criarLabelCarta(way);
		cartaEscondidaLabel.setBounds(0, 0, 110, 154);
		painelJogo.add(cartaEscondidaLabel);

		for (int i = 1; i < deckC.length; i++) {
			Carta c = deckC[i];
			if (c != null) {
				JLabel carta = criarLabelCarta(c.getDiretorio());
				carta.setBounds(120 * i, 0, 110, 154);
				painelJogo.add(carta);
			}
		}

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
}