package gui;

import java.awt.*;
import java.awt.event.*;
import java.net.URL;

import javax.swing.*;

public abstract class TelaJogoSimples extends JFrame {

	private static final long serialVersionUID = 1L;

	protected JPanel fundo;
	protected JPanel painelBotoes;
	protected JButton botaoPuxar;
	protected JButton botaoFicar;
	protected JButton botaoRevanche;
	protected JPanel painelJogo;
	protected JLabel resultado;

	protected static final Color COR_FELTRO    = new Color(53, 101, 77);
	protected static final Color COR_RODAPE    = new Color(0x703A2E);
	protected static final Color COR_DOURADO   = new Color(0xFFD54F);
	protected static final Color COR_MARROM    = new Color(0x33220D);
	protected static final Color COR_RESULTADO = new Color(212, 175, 55);
	protected static final String VERSO = "/baralho_PT_110x154/Verso Vermelho.png";

	protected TelaJogoSimples(String titulo) {
		desenhar(titulo);
		fundo();
		rodape();
		painelJogo();
	}

	private void desenhar(String titulo) {
		setBackground(new Color(162, 206, 184));
		setTitle(titulo);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(700, 600);
		setLocationRelativeTo(null);
		setResizable(false);
	}

	private void fundo() {
		fundo = new JPanel();
		fundo.setBackground(COR_FELTRO);
		setContentPane(fundo);
		fundo.setLayout(null);
	}

	private void rodape() {
		painelBotoes = new JPanel();
		painelBotoes.setBackground(COR_RODAPE);
		painelBotoes.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 5));
		painelBotoes.setBounds(0, 520, 700, 43);
		criarBotoes();
		fundo.add(painelBotoes);
	}

	private void painelJogo() {
		painelJogo = new JPanel();
		painelJogo.setBackground(COR_FELTRO);
		painelJogo.setBounds(10, 10, 666, 500);
		painelJogo.setLayout(null);
		criarLabelResultado();
		fundo.add(painelJogo);
	}

	private void criarLabelResultado() {
		resultado = new JLabel("");
		resultado.setForeground(COR_RESULTADO);
		resultado.setFont(new Font("Henny Penny", Font.BOLD, 42));
		resultado.setHorizontalAlignment(SwingConstants.CENTER);
		resultado.setBounds(100, 218, 466, 60);
	}

	private void criarBotoes() {
		int tamanhoFonte = 14;

		botaoPuxar = criarBotao("Puxar", tamanhoFonte, true);
		botaoPuxar.addActionListener(e -> aoClicarPuxar());
		painelBotoes.add(botaoPuxar);

		botaoRevanche = criarBotao("Revanche", tamanhoFonte, false);
		botaoRevanche.addActionListener(e -> aoClicarRevanche());
		painelBotoes.add(botaoRevanche);

		botaoFicar = criarBotao("Ficar", tamanhoFonte, true);
		botaoFicar.addActionListener(e -> aoClicarFicar());
		painelBotoes.add(botaoFicar);
	}

	private JButton criarBotao(String texto, int fontSize, boolean habilitado) {
		JButton btn = new JButton(texto);
		btn.setFont(new Font("Henny Penny", Font.PLAIN, fontSize));
		btn.setBackground(COR_DOURADO);
		btn.setForeground(COR_MARROM);
		btn.setFocusable(false);
		btn.setEnabled(habilitado);
		return btn;
	}

	protected abstract void aoClicarPuxar();

	protected abstract void aoClicarFicar();

	protected abstract void aoClicarRevanche();

	protected JLabel criarLabelCarta(String caminho) {
		URL url = getClass().getResource(caminho);
		if (url == null) return new JLabel();
		return new JLabel(new ImageIcon(url));
	}

	protected void bloquearBotoes() {
		botaoPuxar.setEnabled(false);
		botaoFicar.setEnabled(false);
		botaoRevanche.setEnabled(true);
	}

	protected void desbloquearBotoes() {
		botaoPuxar.setEnabled(true);
		botaoFicar.setEnabled(true);
		botaoRevanche.setEnabled(false);
	}
}
