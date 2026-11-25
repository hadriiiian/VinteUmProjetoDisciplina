package gui;

import modelo.Carta;
import logica.JogoMultiplayer;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.net.URL;

import javax.swing.*;

public class TelaJogo1v1v1v1 extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel fundo;

	private final JPanel painelBotoes = new JPanel();
	private JButton botaoPuxar;
	private JButton botaoFicar;
	private JButton botaoRevanche;

	private JPanel painelJogo;
	private JogoMultiplayer game = new JogoMultiplayer(4);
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
		setTitle("Partida 4 Jogadores");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(897, 678);
		setLocationRelativeTo(null);
		setResizable(false);
	}

	private void resultado() {
		resultado = new JLabel("");
		resultado.setForeground(new Color(212, 175, 55));
		resultado.setFont(new Font("Henny Penny", Font.BOLD, 42));
		resultado.setHorizontalAlignment(SwingConstants.CENTER);
		resultado.setBounds(0, 364, 737, 50);
	}

	private void botoes() {
		int tamanhoFonte = 16;
		
		botaoPuxar = new JButton("Puxar");
		botaoPuxar.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		botaoPuxar.setBackground(new Color(0xFFD54F));
		botaoPuxar.setForeground(new Color(0x33220D));
		botaoPuxar.setFocusable(false);
		botaoPuxar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(null, "WIP!", "Não implementado", JOptionPane.WARNING_MESSAGE);
			}
		});
		painelBotoes.add(botaoPuxar);

		botaoRevanche = new JButton("Revanche");
		botaoRevanche.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		botaoRevanche.setBackground(new Color(0xFFD54F));
		botaoRevanche.setForeground(new Color(0x33220D));
		botaoRevanche.setEnabled(true);
		botaoRevanche.setFocusable(false);
		botaoRevanche.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(null, "WIP!", "Não implementado", JOptionPane.WARNING_MESSAGE);
			}
		});
		painelBotoes.add(botaoRevanche);
		
		botaoFicar = new JButton("Ficar");
		botaoFicar.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		botaoFicar.setBackground(new Color(0xFFD54F));
		botaoFicar.setForeground(new Color(0x33220D));
		botaoFicar.setFocusable(false);
		botaoFicar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(null, "WIP!", "Não implementado", JOptionPane.WARNING_MESSAGE);
			}
		});
		painelBotoes.add(botaoFicar);
	}

	private void rodape() {
		painelBotoes.setBackground(new Color(0x703A2E));
		painelBotoes.setBounds(0, 590, 897, 100);
		painelBotoes.setLayout(new FlowLayout(FlowLayout.CENTER, 50, 5));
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

	// fundo entra no final pra ficar por baixo dos elementos
	private void imagemFundo() {
		URL url = getClass().getResource("/tela1v1v1v1.png");
		if (url == null) return;
		
		ImageIcon imgIcon = new ImageIcon(url);
		Image reduzida = imgIcon.getImage().getScaledInstance(855, 708, Image.SCALE_SMOOTH);

		JLabel img = new JLabel(new ImageIcon(reduzida));
		img.setBounds(13, -59, 855, 708);
		fundo.add(img);
	}

	private void atualizarMesa(boolean revelar) {
		painelJogo.removeAll();
		painelJogo.add(resultado);

		// monte de cartas no centro da mesa
		for (int k = 0; k < 3; k++) {
			JLabel monte = criarLabelCarta("/baralho_PT_110x154/Verso Vermelho.png");
			monte.setBounds(313 + k * 2, 205 + k * 2, 110, 154);
			painelJogo.add(monte);
		}

		// 0: embaixo, 1: esquerda, 2: em cima, 3: direita
		for (int jogador = 0; jogador < game.getQtdJogadores(); jogador++) {
			Carta[] deck = game.getMao(jogador).getBaralho();
			int qtd = game.getMao(jogador).getQtdCartas();

			for (int i = qtd - 1; i >= 0; i--) {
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

	// rotaciona as cartas dos jogadores laterais
	private JLabel criarLabelCartaDeitada(String way, boolean horario) {
		URL url = getClass().getResource(way);
		if (url == null) {
			return new JLabel();
		}
		Image img = new ImageIcon(url).getImage();
		int largura = img.getWidth(null);
		int altura = img.getHeight(null);

		BufferedImage deitada = new BufferedImage(altura, largura, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = deitada.createGraphics();

		if (horario) {
			g.translate(altura, 0);
			g.rotate(Math.PI / 2);
		} else {
			g.translate(0, largura);
			g.rotate(-Math.PI / 2);
		}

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
