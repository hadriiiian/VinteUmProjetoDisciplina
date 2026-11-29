package gui;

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

public class TelaJogo1v1v1 extends TelaJogoGrande {

	private static final long serialVersionUID = 1L;

	private JogoMultiplayer game = new JogoMultiplayer(3);

	private Persistencia persistencia = new Persistencia();
	private List<Usuario> jogadoresSala;
	private int valorAposta;

	private ControladorJogoRede controladorRede;

	public TelaJogo1v1v1() {
		this((List<Usuario>) null, 0);
	}

	public TelaJogo1v1v1(List<Usuario> jogadoresSala, int valorAposta) {
		super("Partida 1v1v1", 890, 690, 874, 598, 0, 0, 602, 60);
		this.jogadoresSala = jogadoresSala;
		this.valorAposta = Math.max(0, valorAposta);
		adicionarImagemFundo("/tela1v1v1.png", -8, 0, 900, 602, false);
		game.iniciar();
		desenharCartasLocal();
		if (game.isFim()) {
			encerrarPartidaMultiplayer();
		}
		setVisible(true);
	}

	public TelaJogo1v1v1(ClienteRede clienteRede, Servidor servidorHost, Usuario usuario, EstadoMesa estadoInicial) {
		super("Partida 1v1v1", 890, 690, 874, 598, 0, 0, 602, 60);
		adicionarImagemFundo("/tela1v1v1.png", -8, 0, 900, 602, false);
		this.controladorRede = new ControladorJogoRede(
				this, clienteRede, servidorHost, usuario, estadoInicial,
				botaoPuxar, botaoFicar, botaoRevanche, painelBotoes, resultado,
				this::desenharCartasRede
		);
		configurarModoRede(() -> controladorRede.sairParaMenu());
		setVisible(true);
	}

	@Override
	protected Rectangle boundsResultado() {
		return new Rectangle(204, 218, 466, 60);
	}

	@Override
	protected void aoClicarPuxar() {
		if (controladorRede != null) {
			controladorRede.puxar();
			return;
		}
		if (!game.isFim() && game.getVez() == 0) {
			game.compra(0);
			desenharCartasLocal();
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
			desenharCartasLocal();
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
		game = new JogoMultiplayer(3);
		game.iniciar();
		resultado.setText("");
		desbloquearBotoes();
		desenharCartasLocal();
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
		desenharCartasLocal();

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

	private void desenharCartasRede() {
		if (controladorRede == null || controladorRede.getEstadoAtual() == null) return;
		EstadoMesa estado = controladorRede.getEstadoAtual();
		int meuIdx = estado.getMeuIndice();
		int idxEsq = (meuIdx + 1) % 3;
		int idxDir = (meuIdx + 2) % 3;
		boolean revelar = estado.isFim();

		painelJogo.removeAll();
		painelJogo.add(resultado);
		desenharMonte(387, 40);

		desenharMaoPosicao(estado.getJogadores().get(idxEsq).getCartas(), 1, revelar);
		desenharMaoPosicao(estado.getJogadores().get(idxDir).getCartas(), 2, revelar);
		desenharMaoPosicao(estado.getJogadores().get(meuIdx).getCartas(), 0, revelar);

		painelJogo.add(ControladorJogoRede.criarEtiquetaMesa(
				controladorRede.textoJogador(idxEsq, false), 15, 148, 240, 26, 14, Cores.DOURADO));
		painelJogo.add(ControladorJogoRede.criarEtiquetaMesa(
				controladorRede.textoJogador(idxDir, false), 619, 148, 240, 26, 14, Cores.DOURADO));
		painelJogo.add(ControladorJogoRede.criarEtiquetaMesa(
				controladorRede.textoJogador(meuIdx, true), 237, 394, 400, 26, 15, Cores.DOURADO));
		painelJogo.add(ControladorJogoRede.criarEtiquetaMesa(
				controladorRede.textoStatusTurno(), 237, 290, 400, 28, 16, Cores.CREME));

		painelJogo.revalidate();
		painelJogo.repaint();
	}

	private void desenharCartasLocal() {
		painelJogo.removeAll();
		painelJogo.add(resultado);
		desenharMonte(387, 40);

		boolean revelar = game.isFim();
		for (int j = 0; j < 3; j++) {
			List<Carta> cartas = new ArrayList<>();
			for (int i = 0; i < game.getMao(j).getQtdCartas(); i++) {
				cartas.add(game.getMao(j).getCarta(i));
			}
			desenharMaoPosicao(cartas, j, revelar);
		}

		painelJogo.revalidate();
		painelJogo.repaint();
	}

	private void desenharMaoPosicao(List<Carta> cartas, int posVisual, boolean revelar) {
		int qtd = cartas.size();
		if (qtd == 0) return;

		if (posVisual == 0) {
			int step = (qtd <= 3) ? 120 : Math.max(60, 480 / qtd);
			int inicioX = (874 - (110 + (qtd - 1) * step)) / 2;
			for (int i = 0; i < qtd; i++) {
				Carta c = cartas.get(i);
				if (c == null) continue;
				boolean virada = (i == 0 && !revelar);
				String caminho = virada ? VERSO : c.getDiretorio();
				JLabel lbl = criarLabelCarta(caminho);
				lbl.setBounds(inicioX + i * step, 425, 110, 154);
				if (virada) {
					lbl.setToolTipText(c + " (" + c.getValor() + " pontos)");
				}
				painelJogo.add(lbl);
			}
		} else if (posVisual == 1) {
			int step = (qtd <= 2) ? 120 : Math.max(55, 230 / qtd);
			int inicioY = 300 - (110 + (qtd - 1) * step) / 2;
			for (int i = 0; i < qtd; i++) {
				Carta c = cartas.get(i);
				boolean virada = (i == 0 && !revelar) || c == null;
				String caminho = virada ? VERSO : c.getDiretorio();
				JLabel lbl = criarLabelCartaGirada(caminho, true);
				lbl.setBounds(60, inicioY + i * step, 154, 110);
				painelJogo.add(lbl);
			}
		} else {
			int step = (qtd <= 2) ? 120 : Math.max(55, 230 / qtd);
			int inicioY = 300 - (110 + (qtd - 1) * step) / 2;
			for (int i = 0; i < qtd; i++) {
				Carta c = cartas.get(i);
				boolean virada = (i == 0 && !revelar) || c == null;
				String caminho = virada ? VERSO : c.getDiretorio();
				JLabel lbl = criarLabelCartaGirada(caminho, false);
				lbl.setBounds(660, inicioY + (qtd - 1 - i) * step, 154, 110);
				painelJogo.add(lbl);
			}
		}
	}

	public static void main(String[] args) {
		new TelaJogo1v1v1();
	}
}
