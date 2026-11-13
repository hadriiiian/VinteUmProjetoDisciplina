package gui;

import modelo.Carta;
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

	public TelaJogo1v1v1() {
		desenhar();
		fundo();
		rodape();
		painelJogo();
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
		painelJogo.setBackground(new Color(53, 101, 77));
		painelJogo.setBounds(10, 10, 666, 500);
		painelJogo.setLayout(null);
		resultado();
		fundo.add(painelJogo);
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
//	private JLabel criarLabelCarta(String way) {
//		URL url = getClass().getResource(way);
//		if (url == null) {
//	        return new JLabel();
//		}
//		return new JLabel(new ImageIcon(url));
//	}
//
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


