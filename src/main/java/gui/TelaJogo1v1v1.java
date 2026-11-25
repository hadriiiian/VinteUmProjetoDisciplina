package gui;

import java.awt.image.BufferedImage;
import modelo.Carta;
import logica.JogoMultiplayer;

import java.awt.*;
import java.awt.event.*;
import java.net.URL;

import javax.swing.*;

public class TelaJogo1v1v1 extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel fundo;
	
	private final JPanel painelBotoes = new JPanel();
	private JButton botaoPuxar;
	private JButton botaoFicar;
	private JButton botaoRevanche;

	private JPanel painelJogo;
	private JogoMultiplayer game = new JogoMultiplayer(3);
	private JLabel resultado;
	
	private static final String VERSO = "/baralho_PT_110x154/Verso Vermelho.png";

	public TelaJogo1v1v1() {
		ToolTipManager.sharedInstance().setInitialDelay(200);
		desenhar();
		fundo();
		rodape();
		painelJogo();
		game.iniciar();
		desenharCartas();
	}	

	private void resultado() {
		resultado = new JLabel("");
		resultado.setForeground(new Color(212, 175, 55));
		resultado.setFont(new Font("Henny Penny", Font.BOLD, 42));
		resultado.setHorizontalAlignment(SwingConstants.CENTER);
		resultado.setBounds(100, 218, 466, 60);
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
		painelBotoes.setBounds(0, 602, 900, 60);
		painelBotoes.setLayout(new FlowLayout(FlowLayout.CENTER, 50, 5));
		botoes();
		fundo.add(painelBotoes);
	}

	private void painelJogo() {
		painelJogo = new JPanel();
		painelJogo.setOpaque(false);
		painelJogo.setBounds(0, 0, 874, 598);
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
		setTitle("Partida 1v1v1");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(890, 690);
		setLocationRelativeTo(null);
		setResizable(false);
	}

	private void desenharCartas() {
		painelJogo.removeAll();
		painelJogo.add(resultado);

		// monte no centro do topo com 3 cartas deslocadas
		for (int i = 2; i >= 0; i--) {
			JLabel monte = criarLabelCarta(VERSO);
			monte.setBounds(387 + i * 2, 40 + i * 2, 110, 154);
			painelJogo.add(monte);
		}

		// jogador 1 (esquerda): primeira virada, segunda aberta
		JLabel esq1 = criarLabelCartaGirada(VERSO, 90);
		esq1.setBounds(60, 185, 154, 110);
		painelJogo.add(esq1);

		JLabel esq2 = criarLabelCartaGirada(game.getMao(1).getCarta(1).getDiretorio(), 90);
		esq2.setBounds(60, 305, 154, 110);
		painelJogo.add(esq2);

		// jogador 2 (direita): primeira aberta, segunda virada
		JLabel dir1 = criarLabelCartaGirada(game.getMao(2).getCarta(1).getDiretorio(), -90);
		dir1.setBounds(660, 185, 154, 110);
		painelJogo.add(dir1);

		JLabel dir2 = criarLabelCartaGirada(VERSO, -90);
		dir2.setBounds(660, 305, 154, 110);
		painelJogo.add(dir2);	

		// jogador local (embaixo): primeira virada com dica, segunda aberta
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
	
	// gira a carta deitada (90 graus pra direita, -90 pra esquerda)
	private JLabel criarLabelCartaGirada(String way, int graus) {
		URL url = getClass().getResource(way);
		if (url == null) {
			return new JLabel();
		}

		ImageIcon icone = new ImageIcon(url);
		int w = icone.getIconWidth();
		int h = icone.getIconHeight();

		BufferedImage img = new BufferedImage(h, w, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = img.createGraphics();
		g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g2.translate(h / 2.0, w / 2.0);
		g2.rotate(Math.toRadians(graus));
		g2.translate(-w / 2.0, -h / 2.0);
		g2.drawImage(icone.getImage(), 0, 0, null);
		g2.dispose();

		return new JLabel(new ImageIcon(img));
	}
	
	private JLabel criarLabelCarta(String way) {
		URL url = getClass().getResource(way);
		if (url == null) {
			return new JLabel();
		}
		return new JLabel(new ImageIcon(url));
	}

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
