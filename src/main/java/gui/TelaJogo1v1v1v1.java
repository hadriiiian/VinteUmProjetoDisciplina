package gui;

import modelo.Carta;
import logica.Jogo1v1v1v1;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.net.URL;

import javax.swing.*;


public class TelaJogo1v1v1v1 extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel fundo;

	//botões
	private final JPanel painelBotoes = new JPanel();
	private JButton botaoPuxar;
	private JButton botaoFicar;
	private JButton botaoRevanche;

	//jogo
	private JPanel painelJogo;
	private Jogo1v1v1v1 game = new Jogo1v1v1v1();
	private JLabel resultado;

	public TelaJogo1v1v1v1() {
		desenhar();
		fundo();
		rodape();
		painelJogo();
		imagemFundo();
		game.iniciar();
		atualizarMesa();
	}

	private void desenhar() {
		setBackground(new Color(162, 206, 184));
		setTitle("Partida");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(897, 690);
		setLocationRelativeTo(null);
		setResizable(false);
	}

	//desenhar na tela
	private void resultado() {
		resultado = new JLabel("");
		resultado.setForeground(new Color(212, 175, 55));
		resultado.setFont(new Font("Times New Roman", Font.BOLD, 42));
		resultado.setHorizontalAlignment(SwingConstants.CENTER);
		resultado.setBounds(0, 364, 737, 50);
	}

	private void botoes() {

		//botão de ficar
		botaoFicar = new JButton("Ficar");
		botaoFicar.setFont(new Font("Times New Roman", Font.PLAIN, 16));
		botaoFicar.setBounds(190, 12, 100, 37);
		botaoFicar.setFocusable(false);
		botaoFicar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(null, "WIP!", "Não implementado", JOptionPane.WARNING_MESSAGE);
			}
		});
		painelBotoes.add(botaoFicar);

		//botão de revanche
		botaoRevanche = new JButton("Revanche");
		botaoRevanche.setFont(new Font("Times New Roman", Font.PLAIN, 16));
		botaoRevanche.setEnabled(true);
		botaoRevanche.setFocusable(false);
		botaoRevanche.setBounds(botaoFicar.getX() + 200, 12, 100, 37);
		botaoRevanche.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(null, "WIP!", "Não implementado", JOptionPane.WARNING_MESSAGE);
			}
		});
		painelBotoes.add(botaoRevanche);

		//botão de puxar carta
		botaoPuxar = new JButton("Puxar");
		botaoPuxar.setFont(new Font("Times New Roman", Font.PLAIN, 16));
		botaoPuxar.setFocusable(false);
		botaoPuxar.setBounds(botaoRevanche.getX() + 200, 12, 100, 37);
		botaoPuxar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(null, "WIP!", "Não implementado", JOptionPane.WARNING_MESSAGE);
			}
		});
		painelBotoes.add(botaoPuxar);
	}

	private void rodape() {
		painelBotoes.setBackground(new Color(0x703A2E));
		painelBotoes.setBounds(0, 590, 897, 100);
		painelBotoes.setLayout(null);
		botoes();
		fundo.add(painelBotoes);
	}

	private void painelJogo() {
		painelJogo = new JPanel();
		painelJogo.setOpaque(false);
		painelJogo.setBounds(72, 0, 737, 590);
		painelJogo.setLayout(null);
		resultado();
		fundo.add(painelJogo);
	}

	private void fundo() {
		fundo = new JPanel();
		fundo.setBackground(new Color(32, 57, 44));
		setContentPane(fundo);
		fundo.setLayout(null);
	}

	//a imagem é adicionada por último pra ficar atrás das cartas e dos botões
	private void imagemFundo() {
		URL url = getClass().getResource("/tela1v1v1v1.png");
		ImageIcon imgIcon = new ImageIcon(url);

		//imagem original é 1160x960, aqui ela é reduzida pra caber na janela
		Image reduzida = imgIcon.getImage().getScaledInstance(855, 708, Image.SCALE_SMOOTH);

		JLabel img = new JLabel(new ImageIcon(reduzida));
		img.setBounds(13, -59, 855, 708);
		fundo.add(img);
	}

	//funcionalidades
	private void atualizarMesa(boolean revelar) {
		painelJogo.removeAll();
		painelJogo.add(resultado);

		//baralho no centro
		for (int k = 0; k < 3; k++) {
			JLabel monte = criarLabelCarta("/baralho_PT_110x154/Verso Vermelho.png");
			monte.setBounds(313 + k * 2, 205 + k * 2, 110, 154);
			painelJogo.add(monte);
		}

		//jogador 0 = embaixo, 1 = esquerda, 2 = em cima, 3 = direita
		for (int jogador = 0; jogador < Jogo1v1v1v1.QTD_JOGADORES; jogador++) {
			Carta[] deck = game.getMao(jogador).getBaralho();
			int qtd = game.getMao(jogador).getQtdCartas();

			//de trás pra frente pra carta nova ficar por cima da anterior
			for (int i = qtd - 1; i >= 0; i--) {

				//primeira carta fica escondida até o fim da partida
				String way = "/baralho_PT_110x154/Verso Vermelho.png";
				if (i > 0 || revelar) {
					way = deck[i].getDiretorio();
				}

				int inicio = (737 - (110 + (qtd - 1) * 120)) / 2;
				int inicioLateral = 305 - (110 + (qtd - 1) * 120) / 2;
				JLabel carta;

				if (jogador == 0) {
					carta = criarLabelCarta(way);
					carta.setBounds(inicio + i * 120, 416, 110, 154);

					//dica só na carta virada do jogador de baixo (os outros jogadores não têm)
					if (i == 0 && !revelar) {
						carta.setToolTipText("Sua carta virada: " + deck[0].toString());
					}
				} else if (jogador == 1) {
					carta = criarLabelCartaDeitada(way, true);
					carta.setBounds(28, inicioLateral + i * 120, 154, 110);
				} else if (jogador == 2) {
					carta = criarLabelCarta(way);
					carta.setBounds(inicio + i * 120, 20, 110, 154);
				} else {
					carta = criarLabelCartaDeitada(way, false);
					carta.setBounds(555, inicioLateral + i * 120, 154, 110);
				}
				painelJogo.add(carta);
			}
		}

		painelJogo.revalidate();
		painelJogo.repaint();
	}

	private JLabel criarLabelCarta(String way) {
		URL url = getClass().getResource(way);
		if (url == null) {
			return new JLabel();
		}
		return new JLabel(new ImageIcon(url));
	}

	//carta deitada (jogadores da esquerda e da direita)
	private JLabel criarLabelCartaDeitada(String way, boolean horario) {
		URL url = getClass().getResource(way);
		if (url == null) {
			return new JLabel();
		}
		Image img = new ImageIcon(url).getImage();
		int largura = img.getWidth(null);
		int altura = img.getHeight(null);

		//imagem nova com largura e altura trocadas, já que a carta vai ficar deitada
		BufferedImage deitada = new BufferedImage(altura, largura, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = deitada.createGraphics();

		//move o ponto de origem e gira 90 graus (pra direita ou pra esquerda)
		if (horario) {
			g.translate(altura, 0);
			g.rotate(Math.PI / 2);
		} else {
			g.translate(0, largura);
			g.rotate(-Math.PI / 2);
		}

		//desenha a carta original já girada dentro da imagem nova
		g.drawImage(img, 0, 0, null);
		g.dispose();

		return new JLabel(new ImageIcon(deitada));
	}

	private void atualizarMesa() {
		atualizarMesa(false);
	}

	public static void main(String[] args) {

		TelaJogo1v1v1v1 frame = new TelaJogo1v1v1v1();
		frame.setVisible(true);
	}
}

