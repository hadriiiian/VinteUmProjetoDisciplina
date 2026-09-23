package gui;

import modelo.Carta;
import modelo.Baralho;
import modelo.Mao;
import logica.Jogo;

import java.awt.*;
import java.awt.event.*;
import java.net.URL;

import javax.swing.*;

public class TelaJogo extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel fundo;
	private final JPanel painelBotoes = new JPanel();
	private Jogo game = new Jogo();
	private JPanel painelJogo;
	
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
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(600, 600);
		setLocationRelativeTo(null);
		setResizable(false);
		fundo = new JPanel();
		fundo.setBackground(new Color(53, 101, 77));
		setContentPane(fundo);
		

		//botão de ficar
		JButton botaoFicar = new JButton("Ficar");
		botaoFicar.setFont(new Font("DejaVu Sans", Font.PLAIN, 10));
		botaoFicar.setBounds(140, 12, 83, 23);
		botaoFicar.setFocusable(false);
		botaoFicar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
			}
		});
		fundo.setLayout(null);
		painelBotoes.setBackground(new Color(94, 170, 132));
		painelBotoes.setBounds(0, 520, 586, 43);
		painelBotoes.setLayout(null);
		painelBotoes.add(botaoFicar);
		
		//botão de puxar carta
		JButton botaoPuxar = new JButton("Puxar");
		botaoPuxar.setFont(new Font("DejaVu Sans", Font.PLAIN, 10));
		botaoPuxar.setFocusable(false);
		botaoPuxar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				game.jogadorComprar();
				atualizarMesa();
			}
		});
		botaoPuxar.setFocusable(false);
		botaoPuxar.setBounds(363, 12, 83, 23);
		painelBotoes.add(botaoPuxar);
		
		fundo.add(painelBotoes);
		
		painelJogo = new JPanel();
		painelJogo.setBackground(new Color(53, 101, 77));
		painelJogo.setBounds(10, 10, 566, 500);
		painelJogo.setLayout(null);
		
		fundo.add(painelJogo);
		
		Carta cartaEscondida = game.iniciar();
		atualizarMesa();
	}
	
	private void atualizarMesa() {

		painelJogo.removeAll();
		
		Carta[] deckC = game.getC().getBaralho();
		Carta[] deckP = game.getP().getBaralho();
		
		//carta escondida
		ImageIcon iconeCartaEscondida = new ImageIcon(getClass().getResource("/baralho_PT_110x154/Verso Vermelho.png"));
		JLabel cartaEscondidaLabel= new JLabel(iconeCartaEscondida);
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
