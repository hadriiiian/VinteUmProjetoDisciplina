package gui;

import java.awt.Color;
import java.awt.Rectangle;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JLabel;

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

public class TelaJogo1v1v1v1 extends TelaJogoGrande {

	private static final long serialVersionUID = 1L;

	private JogoMultiplayer game = new JogoMultiplayer(4);

	private Persistencia persistencia = new Persistencia();
	private List<Usuario> jogadoresSala;
	private int valorAposta;

	private ControladorJogoRede controladorRede;

	public TelaJogo1v1v1v1() {
		this((List<Usuario>) null, 0);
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

	public TelaJogo1v1v1v1(ClienteRede clienteRede, Servidor servidorHost, Usuario usuario, EstadoMesa estadoInicial) {
		super("Partida 4 Jogadores", 897, 678, 737, 590, 72, 0, 590, 100);
		adicionarImagemFundo("/tela1v1v1v1.png", 13, -59, 855, 708, true);
		this.controladorRede = new ControladorJogoRede(
				this, clienteRede, servidorHost, usuario, estadoInicial,
				botaoPuxar, botaoFicar, botaoRevanche, painelBotoes, resultado,
				this::atualizarMesaRede
		);
		configurarModoRede(() -> controladorRede.sairParaMenu());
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
		if (controladorRede != null) {
			controladorRede.puxar();
			return;
		}
		if (!game.isFim() && game.getVez() == 0) {
			game.compra(0);
			atualizarMesa(game.isFim());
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
			atualizarMesa(game.isFim());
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
		game = new JogoMultiplayer(4);
		game.iniciar();
		resultado.setText("");
		desbloquearBotoes();
		atualizarMesa(false);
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
		atualizarMesa(true);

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
		boolean revelar = estado.isFim();

		painelJogo.removeAll();
		painelJogo.add(resultado);
		desenharMonte(313, 205);

		for (int posVisual = 0; posVisual < 4; posVisual++) {
			int idxReal = (meuIdx + posVisual) % 4;
			JogadorEstado j = estado.getJogadores().get(idxReal);
			desenharMaoPosicao(j.getCartas(), posVisual, revelar);
		}

		painelJogo.add(ControladorJogoRede.criarEtiquetaMesa(
				controladorRede.textoJogador(meuIdx, true), 168, 568, 400, 22, 13, Cores.DOURADO));
		painelJogo.add(ControladorJogoRede.criarEtiquetaMesa(
				controladorRede.textoJogador((meuIdx + 1) % 4, false), 8, 158, 194, 24, 13, Cores.DOURADO));
		painelJogo.add(ControladorJogoRede.criarEtiquetaMesa(
				controladorRede.textoJogador((meuIdx + 2) % 4, false), 168, 176, 400, 24, 13, Cores.DOURADO));
		painelJogo.add(ControladorJogoRede.criarEtiquetaMesa(
				controladorRede.textoJogador((meuIdx + 3) % 4, false), 535, 158, 194, 24, 13, Cores.DOURADO));

		if (!revelar) {
			painelJogo.add(ControladorJogoRede.criarEtiquetaMesa(
					controladorRede.textoStatusTurno(), 0, 376, 737, 26, 15, Cores.CREME));
		}

		painelJogo.revalidate();
		painelJogo.repaint();
	}

	private void atualizarMesa(boolean revelar) {
		painelJogo.removeAll();
		painelJogo.add(resultado);
		desenharMonte(313, 205);

		for (int jogador = 0; jogador < game.getQtdJogadores(); jogador++) {
			List<Carta> cartas = new ArrayList<>();
			for (int i = 0; i < game.getMao(jogador).getQtdCartas(); i++) {
				cartas.add(game.getMao(jogador).getCarta(i));
			}
			desenharMaoPosicao(cartas, jogador, revelar);
		}

		painelJogo.revalidate();
		painelJogo.repaint();
	}

	private void desenharMaoPosicao(List<Carta> cartas, int posVisual, boolean revelar) {
		int qtd = cartas.size();
		if (qtd == 0) return;

		int step = (qtd <= 3) ? 120 : Math.max(55, 360 / qtd);
		int inicio = (737 - (110 + (qtd - 1) * step)) / 2;
		int inicioLateral = 305 - (110 + (qtd - 1) * step) / 2;

		for (int i = qtd - 1; i >= 0; i--) {
			Carta c = cartas.get(i);
			boolean virada = (i == 0 && !revelar) || c == null;
			String way = virada ? VERSO : c.getDiretorio();
			JLabel carta;

			if (posVisual == 0) {
				carta = criarLabelCarta(way);
				carta.setBounds(inicio + i * step, 416, 110, 154);
				if (i == 0 && !revelar && c != null) {
					carta.setToolTipText("Sua carta virada: " + c.toString());
				}
			} else if (posVisual == 1) {
				carta = criarLabelCartaGirada(way, true);
				carta.setBounds(28, inicioLateral + i * step, 154, 110);
			} else if (posVisual == 2) {
				carta = criarLabelCarta(way);
				carta.setBounds(inicio + i * step, 20, 110, 154);
			} else {
				carta = criarLabelCartaGirada(way, false);
				carta.setBounds(555, inicioLateral + i * step, 154, 110);
			}
			painelJogo.add(carta);
		}
	}

	public static void main(String[] args) {
		new TelaJogo1v1v1v1();
	}
}
