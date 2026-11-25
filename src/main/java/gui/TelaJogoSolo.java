package gui;

import modelo.Carta;
import logica.JogoSolo;

import java.awt.*;
import java.awt.event.*;
import java.net.URL;

import javax.swing.*;

public class TelaJogoSolo extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel fundo;
	
	private final JPanel painelBotoes = new JPanel();
	private JButton botaoPuxar;
	private JButton botaoFicar;
	private JButton botaoRevanche;

	private JPanel painelJogo;
	private JogoSolo game = new JogoSolo();
	private JLabel resultado;
	JLabel cartaEscondidaLabel;

	private int dificuldade;
	public static final int FACIL = 0;
	public static final int MEDIO = 1;
	public static final int DIFICIL = 2;

	
	public TelaJogoSolo(int dificuldade) {
		this.dificuldade = dificuldade;
		desenhar();
		fundo();
		rodape();
		painelJogo();
		game.iniciar();
		atualizarMesa();
		setVisible(true);
	}		

	private void resultado() {
		resultado = new JLabel("");
		resultado.setForeground(new Color(212, 175, 55));
		resultado.setFont(new Font("Henny Penny", Font.BOLD, 42));
		resultado.setHorizontalAlignment(SwingConstants.CENTER);
		resultado.setBounds(100, 218, 466, 60);
	}

	private void botoes() {
		int tamanhoFonte = 14;
		
		botaoPuxar = new JButton("Puxar");
		botaoPuxar.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		botaoPuxar.setBackground(new Color(0xFFD54F));
		botaoPuxar.setForeground(new Color(0x33220D));
		botaoPuxar.setFocusable(false);
		botaoPuxar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				game.jogadorComprar();
				if (game.isEstourou()) {
					encerrarPartida();
				}
				atualizarMesa(game.isEstourou());
			}
		});
		painelBotoes.add(botaoPuxar);
		
		botaoRevanche = new JButton("Revanche");
		botaoRevanche.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		botaoRevanche.setBackground(new Color(0xFFD54F));
		botaoRevanche.setForeground(new Color(0x33220D));
		botaoRevanche.setEnabled(false);
		botaoRevanche.setFocusable(false);
		botaoRevanche.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				novaPartida();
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
				if (dificuldade == FACIL)
					game.turnoCpuFacil();					
				else if (dificuldade == MEDIO)
					game.turnoCpuMedio();					
				else if (dificuldade == DIFICIL)
					game.turnoCpuDificil();					
				atualizarMesa(true);
				encerrarPartida();
			}
		});
		painelBotoes.add(botaoFicar);
	}

	private void rodape() {
		painelBotoes.setBackground(new Color(0x703A2E));
		painelBotoes.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 5));
		painelBotoes.setBounds(0, 520, 700, 43);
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
	}

	private void desenhar() {
		setBackground(new Color(162, 206, 184));
		setTitle("Partida");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(700, 600);
		setLocationRelativeTo(null);
		setResizable(false);
	}

	private void novaPartida() {
		game = new JogoSolo();
		game.iniciar();
		resultado.setText("");
		
		botaoRevanche.setEnabled(false);
		botaoPuxar.setEnabled(true);
		botaoFicar.setEnabled(true);
		
		atualizarMesa();
	}
	
	private void encerrarPartida() {
		resultado.setText(game.resultado());
		botaoPuxar.setEnabled(false);
		botaoFicar.setEnabled(false);
		botaoRevanche.setEnabled(true);
	}
	
	private void atualizarMesa(boolean revelarCpu) {
		painelJogo.removeAll();
		painelJogo.add(resultado);
		
		Carta[] deckC = game.getC().getBaralho();
		Carta[] deckP = game.getP().getBaralho();
		
		// primeira carta do croupier comeca virada
		String way = revelarCpu && deckC[0] != null ? deckC[0].getDiretorio() : "/baralho_PT_110x154/Verso Vermelho.png";
		
		cartaEscondidaLabel = criarLabelCarta(way);
		cartaEscondidaLabel.setBounds(0, 0, 110, 154);
		painelJogo.add(cartaEscondidaLabel);
		
		// resto da mao do croupier
		for (int i = 1; i < deckC.length; i++) {
			Carta c = deckC[i];
			if (c != null) {
				JLabel carta = criarLabelCarta(c.getDiretorio());
				carta.setBounds(120 * i, 0, 110, 154);
				painelJogo.add(carta);
			}
		}
		
		// mao do jogador
		for (int i = 0; i < deckP.length; i++) {
			Carta c = deckP[i];
			if (c != null) {
				String caminho = c.getDiretorio();
				JLabel carta = criarLabelCarta(caminho);
				carta.setBounds(i * 120, 346, 110, 154);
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

	private void atualizarMesa() {
		atualizarMesa(false);
	}
	
	public static void main(String[] args) {
		new TelaJogoSolo(1);
	}
}
