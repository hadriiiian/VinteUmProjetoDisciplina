package gui;

import modelo.Carta;
import logica.Jogo;

import java.awt.*;
import java.awt.event.*;
import java.net.MalformedURLException;
import java.net.URL;

import javax.swing.*;


public class TelaJogo1v1v1v1 extends JFrame {
	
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
	
	public TelaJogo1v1v1v1() {
		desenhar();
		fundo();
		painelJogo();
		rodape();
		
		game.iniciar();
		//atualizarMesa();	
	}
	
	private void desenhar() {
		setBackground(new Color(162, 206, 184));
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(700, 600);
		setLocationRelativeTo(null);
		setResizable(false);
	}
	
	//desenhar na tela
	private void resultado() {
		resultado = new JLabel("");
		resultado.setForeground(new Color(212, 175, 55));
		resultado.setFont(new Font("Times New Roman", Font.BOLD, 42));
		resultado.setHorizontalAlignment(SwingConstants.CENTER);
		resultado.setBounds(100, 218, 466, 60);
	}
	
	private void rodape() {
		painelBotoes.setBackground(new Color(0x703A2E));
		painelBotoes.setBounds(0, 520, 686, 43);
		painelJogo.setLayout(null);
		botoes();
		fundo.add(painelBotoes);
	}
	
	private void painelJogo() {
		painelJogo = new JPanel();
		painelJogo.setBackground(new Color(53, 101, 77));
		painelJogo.setBounds(10, 10, 666, 500);
		painelJogo.setLayout(null);
		resultado();
		URL url = getClass().getResource("/baralho_PT_110x154/Verso Vermelho.png");
		JLabel carta = new JLabel(new ImageIcon(url));
		carta.setBounds(0, 0, 110, 154);
		painelJogo.add(carta);
		fundo.add(painelJogo);
	}
	
	private void fundo() {
		fundo = new JPanel();
		fundo.setBackground(new Color(53, 101, 77));
		setContentPane(fundo);
		fundo.setLayout(null);
	}
	
	private void botoes() {
		
		botaoRevanche = new JButton("Revanche");
		
	}
	
	public static void main(String[] args) {
		
		TelaJogo1v1v1v1 frame = new TelaJogo1v1v1v1();
		frame.setVisible(true);
	}
}
