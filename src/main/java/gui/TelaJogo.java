package gui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class TelaJogo extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel fundo;
	private final JPanel painelBotoes = new JPanel();

	/**
	 * Launch the application.
	 */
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

	/**
	 * Create the frame.
	 */
	public TelaJogo() {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(600, 600);
		setLocationRelativeTo(null);
		setResizable(false);
		fundo = new JPanel();
		fundo.setBackground(new Color(53, 101, 77));
		setContentPane(fundo);
		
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
		
		JButton botaoPuxar = new JButton("Puxar");
		botaoPuxar.setFont(new Font("DejaVu Sans", Font.PLAIN, 10));
		botaoPuxar.setFocusable(false);
		botaoPuxar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
			}
		});
		botaoPuxar.setFocusable(false);
		botaoPuxar.setBounds(363, 12, 83, 23);
		painelBotoes.add(botaoPuxar);
		
		fundo.add(painelBotoes);
		
		JPanel painelJogo = new JPanel();
		painelJogo.setBackground(new Color(53, 101, 77));
		painelJogo.setBounds(10, 10, 566, 500);
		painelJogo.setLayout(null);
		
		ImageIcon iconeCartaEscondida = new ImageIcon(getClass().getResource("/baralho_PT_110x154/Verso Vermelho.png"));
		JLabel cartaEscondida= new JLabel(iconeCartaEscondida);
		cartaEscondida.setBounds(0, 0, 110, 154);
		painelJogo.add(cartaEscondida);
		
		
		fundo.add(painelJogo);
	}
}
