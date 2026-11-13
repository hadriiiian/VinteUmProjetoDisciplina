package gui;

import modelo.Carta;
import logica.Jogo;

import java.awt.*;
import java.awt.event.*;
import java.net.URL;

import javax.swing.*;

public class TelaJogo1v1 extends JFrame {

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

	public TelaJogo1v1() {
		ToolTipManager.sharedInstance().setInitialDelay(200);
		desenhar();
		fundo();
		rodape();
		painelJogo();
		game.iniciar();
		atualizarMesa();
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

		//botão de revanche
		botaoRevanche = new JButton("Revanche");
		botaoRevanche.setFont(new Font("Times New Roman", Font.PLAIN, 10));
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
		botaoPuxar.setFont(new Font("Times New Roman", Font.PLAIN, 10));
		botaoPuxar.setFocusable(false);
		botaoPuxar.setBounds(493, 12, 83, 23);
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
		

		//botão de ficar
		botaoFicar = new JButton("Ficar");
		botaoFicar.setFont(new Font("Times New Roman", Font.PLAIN, 10));
		botaoFicar.setBounds(109, 12, 83, 23);
		botaoFicar.setFocusable(false);
		botaoFicar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				game.turnoCpu();
				atualizarMesa(true);
				encerrarPartida();
			}
		});
		painelBotoes.add(botaoFicar);
	}

	private void rodape() {
		painelBotoes.setBackground(new Color(0x703A2E));
		painelBotoes.setBounds(0, 520, 686, 43);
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
		
		//carta escondida
		String way = revelarCpu && deckC[0] != null ? deckC[0].getDiretorio() : "/baralho_PT_110x154/Verso Vermelho.png";

		cartaEscondidaLabel = criarLabelCarta(way);
		cartaEscondidaLabel.setBounds(0, 0, 110, 154);
		painelJogo.add(cartaEscondidaLabel);
		
		
		//dealer
		for (int i = 1; i < deckC.length; i++) {
			Carta c = deckC[i];
			if (c != null) {
				JLabel carta = criarLabelCarta(c.getDiretorio());
				carta.setBounds(120 * i, 0, 110, 154);
	            painelJogo.add(carta);
			}
		}
		
		//jogador
		for (int i = 0; i < deckP.length; i++) {
			Carta c = deckP[i];
			if (c != null) {
				//a primeira carta do jogador fica virada até o fim da rodada!
				boolean virada = (i == 0 && !revelarCpu);

				//usa o verso quando a carta está virada
				String caminho = virada ? "/baralho_PT_110x154/Verso Vermelho.png" : c.getDiretorio();
				JLabel carta = criarLabelCarta(caminho);
				carta.setBounds(i * 120, 346, 110, 154);

				//dica mostrando qual é a carta, só enquanto ela está ainda virada!!
				if (virada) {
					carta.setToolTipText("Sua carta: " + c + " (" + c.getValor() + " pontos)");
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

	private void atualizarMesa() {
		atualizarMesa(false);
	}
	
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					TelaJogo1v1 frame = new TelaJogo1v1();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}
}


