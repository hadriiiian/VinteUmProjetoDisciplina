package gui;

import modelo.Carta;
import logica.Jogo;

import java.awt.*;
import java.awt.event.*;
import java.net.URL;

import javax.swing.*;

public class TelaJogoSolo extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel fundo;
	
	//botões
	private final JPanel painelBotoes = new JPanel();
	private JButton botaoPuxar;
	private JButton botaoFicar;
	private JButton botaoRevanche;

	//jogo
	private JPanel painelJogo;
	private Jogo game = new Jogo();
	private JLabel resultado;
	JLabel cartaEscondidaLabel;
	
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					TelaJogoSolo frame = new TelaJogoSolo();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public TelaJogoSolo() {
		desenhar();
		fundo();
		painelBotoes();
		painelJogo();
		game.iniciar();
		atualizarMesa();
	}	

	//desenhar na tela
	private void painelJogo() {
		painelJogo = new JPanel();
		painelJogo.setBackground(new Color(53, 101, 77));
		painelJogo.setBounds(10, 10, 666, 500);
		painelJogo.setLayout(null);
		resultado();
		fundo.add(painelJogo);
	}

	private void resultado() {
		resultado = new JLabel("");
		resultado.setForeground(new Color(212, 175, 55));
		resultado.setFont(new Font("Times New Normal", Font.BOLD, 42));
		resultado.setHorizontalAlignment(SwingConstants.CENTER);
		resultado.setBounds(100, 218, 466, 60);
	}

	private void botoes() {

		//botão de revanche
		botaoRevanche = new JButton("Revanche");
		botaoRevanche.setFont(new Font("Times New Normal", Font.PLAIN, 10));
		botaoRevanche.setEnabled(false);
		botaoRevanche.setFocusable(false);
		botaoRevanche.setBounds(301, 12, 83, 23);
		botaoRevanche.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				novaPartida();
			}
		});
		painelBotoes.add(botaoRevanche);
		
		//botão de puxar carta
		botaoPuxar = new JButton("Puxar");
		botaoPuxar.setFont(new Font("Times New Normal", Font.PLAIN, 10));
		botaoPuxar.setFocusable(false);
		botaoPuxar.setFocusable(false);
		botaoPuxar.setBounds(493, 12, 83, 23);
		botaoPuxar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				game.jogadorComprar();
				if (game.getP().totalDePontosAtual() > 21) {
					botaoPuxar.setEnabled(false);
					encerrarPartida();
				}
				atualizarMesa();
			}
		});
		painelBotoes.add(botaoPuxar);
		

		//botão de ficar
		botaoFicar = new JButton("Ficar");
		botaoFicar.setFont(new Font("Times New Normal", Font.PLAIN, 10));
		botaoFicar.setBounds(109, 12, 83, 23);
		botaoFicar.setFocusable(false);
		botaoFicar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				while (game.getC().totalDePontosAtual() < 17) {
					game.cpuComprar();
				}
				
				atualizarMesa(true, game.getC().getBaralho()[0]);
				
				encerrarPartida();
			}
		});
		painelBotoes.add(botaoFicar);
	}

	private void painelBotoes() {
		painelBotoes.setBackground(new Color(94, 170, 132));
		painelBotoes.setBounds(0, 520, 686, 43);
		painelBotoes.setLayout(null);
		botoes();
		fundo.add(painelBotoes);
	}

	private void fundo() {
		fundo = new JPanel();
		fundo.setBackground(new Color(53, 101, 77));
		setContentPane(fundo);
		fundo.setLayout(null);		
	}

	private void desenhar() {
		setBackground(new Color(162, 206, 184));
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(700, 600);
		setLocationRelativeTo(null);
		setResizable(false);
	}

	//funcionalidades
	private void novaPartida() {
		game = new Jogo();
		game.iniciar();
		resultado.setText("");
		
		botaoRevanche.setEnabled(false);
		botaoPuxar.setEnabled(true);
		botaoFicar.setEnabled(true);
		
		atualizarMesa();
	}
	
	private void encerrarPartida() {
		vencedor();
		botaoPuxar.setEnabled(false);
		botaoFicar.setEnabled(false);
		botaoRevanche.setEnabled(true);
	}
	
	private void vencedor() {
		int p = game.getP().totalDePontosAtual();
		int c = game.getC().totalDePontosAtual();
				
		if(p > 21)
			resultado.setText("Você Perdeu!");
		else if(c > 21)
			resultado.setText("Você Ganhou!!");
		else if (p > c) {
			resultado.setText("Você Ganhou!");
		} else if (c > p) {
			resultado.setText("Você Perdeu!");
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


