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
import rede.ClienteRede;
import rede.EstadoMesa;
import rede.EstadoMesa.JogadorEstado;
import rede.Servidor;

public class TelaJogo1v1 extends TelaJogoSimples {

	private static final long serialVersionUID = 1L;

	private JogoMultiplayer game = new JogoMultiplayer(2);

	private Persistencia persistencia = new Persistencia();
	private List<Usuario> jogadoresSala;
	private int valorAposta;

	private ControladorJogoRede controladorRede;

	public TelaJogo1v1() {
		this((List<Usuario>) null, 0);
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

	public TelaJogo1v1(ClienteRede clienteRede, Servidor servidorHost, Usuario usuario, EstadoMesa estadoInicial) {
		super("Partida 1v1");
		ToolTipManager.sharedInstance().setInitialDelay(200);
		this.controladorRede = new ControladorJogoRede(
				this, clienteRede, servidorHost, usuario, estadoInicial,
				botaoPuxar, botaoFicar, botaoRevanche, painelBotoes, resultado,
				this::atualizarMesaRede
		);
		configurarModoRede(() -> controladorRede.sairParaMenu());
		setVisible(true);
	}

	@Override
	protected void aoClicarPuxar() {
		if (controladorRede != null) {
			controladorRede.puxar();
			return;
		}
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
		if (controladorRede != null) {
			controladorRede.ficar();
			return;
		}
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
		if (controladorRede != null) {
			controladorRede.revanche();
			return;
		}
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
		atualizarMesa();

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

	private void atualizarMesaRede() {
		if (controladorRede == null || controladorRede.getEstadoAtual() == null) return;
		EstadoMesa estado = controladorRede.getEstadoAtual();
		int meuIdx = estado.getMeuIndice();
		int advIdx = (meuIdx + 1) % 2;
		boolean revelar = estado.isFim();

		painelJogo.removeAll();
		painelJogo.add(resultado);

		JogadorEstado adv = estado.getJogadores().get(advIdx);
		List<Carta> cartasAdv = adv.getCartas();
		int stepAdv = Math.min(120, 540 / Math.max(1, cartasAdv.size()));
		for (int i = 0; i < cartasAdv.size(); i++) {
			Carta c = cartasAdv.get(i);
			String caminho = (i == 0 && !revelar) || c == null ? VERSO : c.getDiretorio();
			JLabel carta = criarLabelCarta(caminho);
			carta.setBounds(stepAdv * i, 0, 110, 154);
			painelJogo.add(carta);
		}

		JogadorEstado meu = estado.getJogadores().get(meuIdx);
		List<Carta> minhasCartas = meu.getCartas();
		int stepMeu = Math.min(120, 540 / Math.max(1, minhasCartas.size()));
		for (int i = 0; i < minhasCartas.size(); i++) {
			Carta c = minhasCartas.get(i);
			if (c != null) {
				boolean virada = (i == 0 && !revelar);
				String caminho = virada ? VERSO : c.getDiretorio();
				JLabel carta = criarLabelCarta(caminho);
				carta.setBounds(i * stepMeu, 346, 110, 154);
				if (virada) {
					carta.setToolTipText(c + " (" + c.getValor() + " pontos)");
				}
				painelJogo.add(carta);
			}
		}

		painelJogo.add(ControladorJogoRede.criarEtiquetaMesa(
				controladorRede.textoJogador(advIdx, false), 0, 160, 666, 26, 15, Cores.DOURADO));
		painelJogo.add(ControladorJogoRede.criarEtiquetaMesa(
				controladorRede.textoStatusTurno(), 0, 188, 666, 26, 16, Cores.CREME));
		painelJogo.add(ControladorJogoRede.criarEtiquetaMesa(
				controladorRede.textoJogador(meuIdx, true), 0, 314, 666, 26, 15, Cores.DOURADO));

		painelJogo.revalidate();
		painelJogo.repaint();
	}

	private void atualizarMesa() {
		painelJogo.removeAll();
		painelJogo.add(resultado);
		boolean revelar = game.isFim();

		Carta[] deckAdv = game.getMao(1).getBaralho();
		int qtdAdv = game.getMao(1).getQtdCartas();
		int stepAdv = Math.min(120, 540 / Math.max(1, qtdAdv));
		for (int i = 0; i < qtdAdv; i++) {
			Carta c = deckAdv[i];
			if (c != null) {
				String caminho = (i == 0 && !revelar) ? VERSO : c.getDiretorio();
				JLabel carta = criarLabelCarta(caminho);
				carta.setBounds(stepAdv * i, 0, 110, 154);
				painelJogo.add(carta);
			}
		}

		Carta[] deckP = game.getMao(0).getBaralho();
		int qtdP = game.getMao(0).getQtdCartas();
		int stepP = Math.min(120, 540 / Math.max(1, qtdP));
		for (int i = 0; i < qtdP; i++) {
			Carta c = deckP[i];
			if (c != null) {
				boolean virada = (i == 0 && !revelar);
				String caminho = virada ? VERSO : c.getDiretorio();
				JLabel carta = criarLabelCarta(caminho);
				carta.setBounds(i * stepP, 346, 110, 154);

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
