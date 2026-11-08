package gui;

import modelo.Carta;
import logica.Jogo;

import java.awt.*;
import java.awt.event.*;
import java.net.URL;

import javax.swing.*;


public class TelaJogo1v1v1v1 extends JFrame {

	private JPanel fundo;
	
	private final JPanel painelBotoes = new JPanel();
	private JButton botaoPuxar;
	private JButton botaoFicar;
	private JButton botaoRevanche;
	
	private JPanel painelJogo;
	private Jogo game = new Jogo();
	private JLabel resultado;
	JLabel cartaEscondidaLabel;
	
}
