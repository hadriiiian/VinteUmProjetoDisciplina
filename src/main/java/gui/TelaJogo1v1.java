package gui;

import modelo.Carta;
import logica.JogoMultiplayer;

import java.awt.*;
import java.awt.event.*;
import java.net.URL;

import javax.swing.*;

public class TelaJogo1v1 extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel fundo;
	
	private final JPanel painelBotoes = new JPanel();
	private JButton botaoPuxar;
	private JButton botaoFicar;
	private JButton botaoRevanche;

	private JPanel painelJogo;
	private JogoMultiplayer game = new JogoMultiplayer(2);
	private JLabel resultado;

	public TelaJogo1v1() {
		ToolTipManager.sharedInstance().setInitialDelay(200);
		desenhar();
		fundo();
		rodape();
		painelJogo();
		game.iniciar();
		atualizarMesa();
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
		painelBotoes.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 5));
		painelBotoes.setBounds(0, 520, 686, 43);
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
		setTitle("Partida 1v1");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(700, 600);
		setLocationRelativeTo(null);
		setResizable(false);
	}

	private void atualizarMesa() {
		painelJogo.removeAll();
		painelJogo.add(resultado);
		
		// adversario (jogador 1 no topo)
		Carta[] deckAdv = game.getMao(1).getBaralho();
		for (int i = 0; i < game.getMao(1).getQtdCartas(); i++) {
			Carta c = deckAdv[i];
			if (c != null) {
				// primeira carta do adversario fica virada
				String caminho = (i == 0) ? "/baralho_PT_110x154/Verso Vermelho.png" : c.getDiretorio();
				JLabel carta = criarLabelCarta(caminho);
				carta.setBounds(120 * i, 0, 110, 154);
				painelJogo.add(carta);
			}
		}
		
		// jogador local (jogador 0 embaixo)
		Carta[] deckP = game.getMao(0).getBaralho();
		for (int i = 0; i < game.getMao(0).getQtdCartas(); i++) {
			Carta c = deckP[i];
			if (c != null) {
				// primeira carta do jogador fica virada com dica de mouse
				boolean virada = (i == 0);
				String caminho = virada ? "/baralho_PT_110x154/Verso Vermelho.png" : c.getDiretorio();
				JLabel carta = criarLabelCarta(caminho);
				carta.setBounds(i * 120, 346, 110, 154);

				if (virada) {
					carta.setToolTipText(c + " (" + c.getValor() + " pontos)");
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
