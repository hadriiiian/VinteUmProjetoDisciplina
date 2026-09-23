package gui;

import modelo.Carta;
//import modelo.Baralho;
//import modelo.Mao;
import logica.Jogo;

import java.awt.*;
import java.awt.event.*;
import java.net.URL;

import javax.swing.*;
import javax.swing.border.TitledBorder;

public class TelaJogo extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel fundo;
	private final JPanel painelBotoes = new JPanel();
	private Jogo game = new Jogo();
	private JPanel painelJogo;
	private JLabel resultado;
	JLabel cartaEscondidaLabel;
	
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					TelaJogo frame = new TelaJogo();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public TelaJogo() {
		setBackground(new Color(162, 206, 184));
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(700, 600);
		setLocationRelativeTo(null);
		setResizable(false);
		fundo = new JPanel();
		fundo.setBackground(new Color(53, 101, 77));
		setContentPane(fundo);
		
		//botão de puxar carta
		JButton botaoPuxar = new JButton("Puxar");
		botaoPuxar.setFont(new Font("DejaVu Sans", Font.PLAIN, 10));
		botaoPuxar.setFocusable(false);
		botaoPuxar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				game.jogadorComprar();
				if (game.getP().totalDePontosAtual() > 21) {
					botaoPuxar.setEnabled(false);
					vencedor();
				}
				atualizarMesa(true, game.getC().getBaralho()[0]);
			}
		});
		botaoPuxar.setFocusable(false);
		botaoPuxar.setBounds(429, 12, 83, 23);
		painelBotoes.add(botaoPuxar);
		

		//botão de ficar
		JButton botaoFicar = new JButton("Ficar");
		botaoFicar.setFont(new Font("DejaVu Sans", Font.PLAIN, 10));
		botaoFicar.setBounds(173, 12, 83, 23);
		botaoFicar.setFocusable(false);
		botaoFicar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				botaoPuxar.setEnabled(false);
				botaoFicar.setEnabled(false);
				
				while (game.getC().totalDePontosAtual() < 17) {
					game.cpuComprar();
				}
				
				atualizarMesa(true, game.getC().getBaralho()[0]);
				
				vencedor();
			}
		});
		fundo.setLayout(null);
		painelBotoes.setBackground(new Color(94, 170, 132));
		painelBotoes.setBounds(0, 520, 686, 43);
		painelBotoes.setLayout(null);
		painelBotoes.add(botaoFicar);
		
		fundo.add(painelBotoes);
		
		painelJogo = new JPanel();
		painelJogo.setBackground(new Color(53, 101, 77));
		painelJogo.setBounds(10, 10, 666, 500);
		painelJogo.setLayout(null);
		
		resultado = new JLabel("");
		resultado.setForeground(new Color(212, 175, 55));
		resultado.setFont(new Font("Times New Normal", Font.BOLD, 42));
		resultado.setHorizontalAlignment(SwingConstants.CENTER);
		resultado.setBounds(100, 200, 466, 60);
		
		fundo.add(painelJogo);
		
		game.iniciar();
		atualizarMesa();
	}	

	//funcionalidades
	private void vencedor() {
		if (game.getC().totalDePontosAtual() > game.getP().totalDePontosAtual() || game.getP().totalDePontosAtual() > 21) {
			resultado.setText("Você Perdeu!");
		} else if (game.getC().totalDePontosAtual() < game.getP().totalDePontosAtual() || game.getC().totalDePontosAtual() > 21) {
			resultado.setText("Você Ganhou!");
		} else {
			resultado.setText("Empate!");
		}
		resultado.repaint();
	}
	
	private void atualizarMesa(boolean ficar, Carta escondida) {

		painelJogo.removeAll();
		painelJogo.add(resultado);
		
		Carta[] deckC = game.getC().getBaralho();
		Carta[] deckP = game.getP().getBaralho();
		
		//carta escondida
		ImageIcon iconeCartaEscondida;
		if (ficar == true) {
			String caminho = escondida.getDiretorio();
			URL url = getClass().getResource(caminho);
			
			iconeCartaEscondida = new ImageIcon(url);
		} else {
			iconeCartaEscondida = new ImageIcon(getClass().getResource("/baralho_PT_110x154/Verso Vermelho.png"));
		}
		cartaEscondidaLabel = new JLabel(iconeCartaEscondida);
		cartaEscondidaLabel.setBounds(0, 0, 110, 154);
		painelJogo.add(cartaEscondidaLabel);
		
		//dealer
		for (int i = 1; i < deckC.length; i++) {
			Carta c = deckC[i];
			if (c != null) {
				String caminho = c.getDiretorio();
				URL url = getClass().getResource(caminho);
				
				ImageIcon ic = new ImageIcon(url);
				JLabel carta= new JLabel(ic);
				
				carta.setBounds(120 + (120 * (i - 1)), 0, 110, 154);
				painelJogo.add(carta);
			}
		}
		
		//jogador
		for (int i = 0; i < deckP.length; i++) {
			Carta c = deckP[i];
			if (c != null) {
				String caminho = c.getDiretorio();
				URL url = getClass().getResource(caminho);
				
				if(url == null) {
					System.out.println("NAO ENCONTROU: " + caminho);
					}
				
				ImageIcon ic = new ImageIcon(url);
				JLabel carta= new JLabel(ic);
				
				carta.setBounds(i * 120, 346, 110, 154);
				painelJogo.add(carta);
			}
		}
		
		painelJogo.revalidate();
		painelJogo.repaint();
	}

	private void atualizarMesa() {

		painelJogo.removeAll();
		painelJogo.add(resultado);

		
		Carta[] deckC = game.getC().getBaralho();
		Carta[] deckP = game.getP().getBaralho();
		
		//carta escondida
		ImageIcon iconeCartaEscondida = new ImageIcon(getClass().getResource("/baralho_PT_110x154/Verso Vermelho.png"));
		
		cartaEscondidaLabel = new JLabel(iconeCartaEscondida);
		cartaEscondidaLabel.setBounds(0, 0, 110, 154);
		painelJogo.add(cartaEscondidaLabel);
		
		JLabel resultado_1 = new JLabel("");
		resultado_1.setHorizontalAlignment(SwingConstants.CENTER);
		resultado_1.setForeground(new Color(255, 215, 0));
		resultado_1.setFont(new Font("Times New Normal", Font.BOLD, 40));
		resultado_1.setBounds(203, 251, 260, 40);
		painelJogo.add(resultado_1);
		
		//dealer
		for (int i = 1; i < deckC.length; i++) {
			Carta c = deckC[i];
			if (c != null) {
				String caminho = c.getDiretorio();
				URL url = getClass().getResource(caminho);
				
				ImageIcon ic = new ImageIcon(url);
				JLabel carta= new JLabel(ic);
				
				carta.setBounds(120 + (120 * (i - 1)), 0, 110, 154);
				painelJogo.add(carta);
			}
		}
		
		//jogador
		for (int i = 0; i < deckP.length; i++) {
			Carta c = deckP[i];
			if (c != null) {
				String caminho = c.getDiretorio();
				URL url = getClass().getResource(caminho);
				
				if(url == null) {
					System.out.println("NAO ENCONTROU: " + caminho);
					}
				
				ImageIcon ic = new ImageIcon(url);
				JLabel carta= new JLabel(ic);
				
				carta.setBounds(i * 120, 346, 110, 154);
				painelJogo.add(carta);
			}
		}
		
		painelJogo.revalidate();
		painelJogo.repaint();
	}
}


