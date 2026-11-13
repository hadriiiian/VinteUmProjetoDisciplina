package gui;

import java.awt.image.BufferedImage; // NOVO: usado para girar a imagem da carta

import modelo.Carta;
import modelo.Baralho; // NOVO
import modelo.Mao;     // NOVO
import logica.Jogo;

import java.awt.*;
import java.awt.event.*;
import java.net.URL;

import javax.swing.*;

public class TelaJogo1v1v1 extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel fundo;
	
	//botões
	private final JPanel painelBotoes = new JPanel();
	private JButton botaoPuxar;
	private JButton botaoFicar;
	private JButton botaoRevanche;
	

	//jogo
	private JPanel painelJogo;
//	private Jogo game = new Jogo();
	private JLabel resultado;
	JLabel cartaEscondidaLabel;
	
	private static final String VERSO = "/baralho_PT_110x154/Verso Vermelho.png"; // NOVO
	// NOVO: baralho e as mãos dos 3 jogadores
	private Baralho baralho;
	private Mao maoJogador;  // você (embaixo)
	private Mao maoEsquerda; // jogador da esquerda
	private Mao maoDireita;  // jogador da direita
	
	public TelaJogo1v1v1() {
		ToolTipManager.sharedInstance().setInitialDelay(200);
		desenhar();
		fundo();
		rodape();
		painelJogo();
		distribuirCartas();
		desenharCartas(); // NOVO: coloca as cartas na mesa
//		game.iniciar();
//		atualizarMesa();
	}	

	//desenhar na tela
	private void resultado() {
		resultado = new JLabel("");
		resultado.setForeground(new Color(212, 175, 55));
		resultado.setFont(new Font("Times New Roman", Font.BOLD, 42));
		resultado.setHorizontalAlignment(SwingConstants.CENTER);
		resultado.setBounds(100, 218, 466, 60);
	}

	private void botoes() {

		//botão de ficar
		botaoFicar = new JButton("Ficar");
		botaoFicar.setFont(new Font("Times New Roman", Font.PLAIN, 16));
		botaoFicar.setBounds(190, 12, 100, 37);
		botaoFicar.setFocusable(false);
		botaoFicar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
//				game.turnoCpu();
//				atualizarMesa(true);
//				encerrarPartida();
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
//				novaPartida();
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
//				game.jogadorComprar();
//				if (game.isEstourou()) {
//					encerrarPartida();
//				}
//				atualizarMesa(game.isEstourou());
				JOptionPane.showMessageDialog(null, "WIP!", "Não implementado", JOptionPane.WARNING_MESSAGE);
			}
		});
		painelBotoes.add(botaoPuxar);
		

	}

	private void rodape() {
		painelBotoes.setBackground(new Color(0x703A2E));
		painelBotoes.setBounds(0, 598, 900, 60);
		painelBotoes.setLayout(null);
		botoes();
		fundo.add(painelBotoes);
	}

	private void painelJogo() {
		painelJogo = new JPanel();
		painelJogo.setOpaque(false);
		painelJogo.setBounds(0, 0, 874, 598); // ALTERADO: cobre a mesa toda (era 10, 10, 680, 588)
		painelJogo.setLayout(null);
		resultado();
		fundo.add(painelJogo);
		fundo.setComponentZOrder(painelJogo, 0);
	}
	
	private void fundo() {
		fundo = new JPanel();
		fundo.setBackground(new Color(53, 101, 77));
		setContentPane(fundo);
		fundo.setLayout(null);
		
		URL url = getClass().getResource("/tela1v1v1.png");
		
		ImageIcon imgIcon = new ImageIcon(url);
		
		JLabel img = new JLabel(imgIcon);
		img.setBounds(-8, 0, 900, 602);
		add(img);
	}

	private void desenhar() {
		setBackground(new Color(162, 206, 184));
		setTitle("Partida");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(890, 690);
		setLocationRelativeTo(null);
		setResizable(false);
	}

	//funcionalidades
//	private void novaPartida() {
//		game = new Jogo();
//		game.iniciar();
//		resultado.setText("");
//		
//		botaoRevanche.setEnabled(false);
//		botaoPuxar.setEnabled(true);
//		botaoFicar.setEnabled(true);
//		
//		atualizarMesa();
//	}
	
	// NOVO: coloca as cartas na mesa
	private void desenharCartas() {
		painelJogo.removeAll();
		painelJogo.add(resultado);

		// monte no topo (3 cartas levemente deslocadas para parecer um monte)
		for (int i = 2; i >= 0; i--) {
			JLabel monte = criarLabelCarta(VERSO);
			monte.setBounds(387 + i * 2, 40 + i * 2, 110, 154);
			painelJogo.add(monte);
		} // ALTERADO: o for fecha aqui, antes das cartas das laterais

		// jogador da esquerda (carta de cima virada, a de baixo aberta)
		JLabel esq1 = criarLabelCartaGirada(VERSO, 90);
		esq1.setBounds(60, 185, 154, 110);
		painelJogo.add(esq1);

		JLabel esq2 = criarLabelCartaGirada(maoEsquerda.getCarta(1).getDiretorio(), 90);
		esq2.setBounds(60, 305, 154, 110);
		painelJogo.add(esq2);

		// jogador da direita (carta de cima aberta, a de baixo virada)
		JLabel dir1 = criarLabelCartaGirada(maoDireita.getCarta(1).getDiretorio(), -90);
		dir1.setBounds(660, 185, 154, 110);
		painelJogo.add(dir1);

		JLabel dir2 = criarLabelCartaGirada(VERSO, -90);
		dir2.setBounds(660, 305, 154, 110);
		painelJogo.add(dir2);	
		
		

		// você (embaixo): primeira carta virada, segunda aberta
		JLabel virada = criarLabelCarta(VERSO);
		virada.setBounds(322, 425, 110, 154);

		// dica em texto ao passar o mouse, mostrando qual é a sua carta virada
		Carta minhaCarta = maoJogador.getCarta(0);
		virada.setToolTipText("Sua carta: " + minhaCarta + " (" + minhaCarta.getValor() + " pontos)");

		painelJogo.add(virada);

		// NOVO (de volta): a sua segunda carta, com a frente aparecendo
		JLabel aberta = criarLabelCarta(maoJogador.getCarta(1).getDiretorio());
		aberta.setBounds(442, 425, 110, 154);
		painelJogo.add(aberta);

		painelJogo.revalidate(); // NOVO (de volta): atualiza o layout
		painelJogo.repaint();    // NOVO (de volta): redesenha a tela
	}
	
	// NOVO: carta girada (90 = gira para a direita, -90 = gira para a esquerda)
	private JLabel criarLabelCartaGirada(String way, int graus) {
		URL url = getClass().getResource(way);
		if (url == null) {
			return new JLabel();
		}

		ImageIcon icone = new ImageIcon(url);
		int w = icone.getIconWidth();
		int h = icone.getIconHeight();

		// a imagem nova tem largura e altura trocadas (a carta fica deitada)
		BufferedImage img = new BufferedImage(h, w, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = img.createGraphics();
		g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g2.translate(h / 2.0, w / 2.0);          // vai para o centro da imagem nova
		g2.rotate(Math.toRadians(graus));        // gira
		g2.translate(-w / 2.0, -h / 2.0);        // volta para desenhar a carta original
		g2.drawImage(icone.getImage(), 0, 0, null);
		g2.dispose();

		return new JLabel(new ImageIcon(img));
	}
	
	// NOVO: cria o baralho e dá 2 cartas para cada jogador
	private void distribuirCartas() {
		baralho = new Baralho();
		maoJogador = new Mao();
		maoEsquerda = new Mao();
		maoDireita = new Mao();

		for (int i = 0; i < 2; i++) {
			maoJogador.addCartas(baralho.puxarCarta());
			maoEsquerda.addCartas(baralho.puxarCarta());
			maoDireita.addCartas(baralho.puxarCarta());
		}
	}
	
//	
//	private void encerrarPartida() {
//		resultado.setText(game.resultado());
//		botaoPuxar.setEnabled(false);
//		botaoFicar.setEnabled(false);
//		botaoRevanche.setEnabled(true);
//	}
//	
//	private void atualizarMesa(boolean revelarCpu) {
//		painelJogo.removeAll();
//		painelJogo.add(resultado);
//		
//		Carta[] deckC = game.getC().getBaralho();
//		Carta[] deckP = game.getP().getBaralho();
//		
//		//carta escondida
//		String way = revelarCpu && deckC[0] != null ? deckC[0].getDiretorio() : "/baralho_PT_110x154/Verso Vermelho.png";
//		
//		cartaEscondidaLabel = criarLabelCarta(way);
//		cartaEscondidaLabel.setBounds(0, 0, 110, 154);
//		painelJogo.add(cartaEscondidaLabel);
//		
//		//dealer
//		for (int i = 1; i < deckC.length; i++) {
//			Carta c = deckC[i];
//			if (c != null) {
//				JLabel carta = criarLabelCarta(c.getDiretorio());
//				carta.setBounds(120 * i, 0, 110, 154);
//	            painelJogo.add(carta);
//			}
//		}
//		
//		//jogador
//		for (int i = 0; i < deckP.length; i++) {
//			Carta c = deckP[i];
//			if (c != null) {
//				String caminho = c.getDiretorio();
//				JLabel carta = criarLabelCarta(caminho);
//				carta.setBounds(i * 120, 346, 110, 154);
//				painelJogo.add(carta);
//			}
//		}
//		
//		painelJogo.revalidate();
//		painelJogo.repaint();
//	}
//	
	private JLabel criarLabelCarta(String way) {
		URL url = getClass().getResource(way);
		if (url == null) {
	        return new JLabel();
		}
		return new JLabel(new ImageIcon(url));
	}
	

//	private void atualizarMesa() {
//		atualizarMesa(false);
//	}
	
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					TelaJogo1v1v1 frame = new TelaJogo1v1v1();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}
}


