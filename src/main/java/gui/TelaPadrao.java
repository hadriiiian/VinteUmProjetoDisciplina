package gui;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import logica.AuthService;

public abstract class TelaPadrao extends TelaBase {

	private static final long serialVersionUID = 1L;

	protected JPanel painelTitulo;
	protected JPanel painelRodape;

	protected TelaPadrao(AuthService auth, TelaLogin login, String titulo, int largura, int altura) {
		this(auth, login, titulo, largura, altura, true);
	}

	protected TelaPadrao(AuthService auth, TelaLogin login, String titulo, int largura, int altura, boolean rodapeExiste) {
		this(auth, login, titulo, largura, altura, rodapeExiste, 0, 20);
	}

	protected TelaPadrao(AuthService auth, TelaLogin login, String titulo, int largura, int altura, boolean rodapeExiste, int yTitulo) {
		this(auth, login, titulo, largura, altura, rodapeExiste, 0, yTitulo);
	}

	protected TelaPadrao(AuthService auth, TelaLogin login, String titulo, int largura, int altura,
			boolean rodapeExiste, int xAdicionalTitulo, int yTitulo) {
		super(auth, login, largura, altura, null);
		titulo(titulo, xAdicionalTitulo, yTitulo);
		if (rodapeExiste) {
			rodape();
		}
	}

	protected void titulo(String texto) {
		titulo(texto, 0, 20);
	}

	protected void titulo(String texto, int yTitulo) {
		titulo(texto, 0, yTitulo);
	}

	protected void titulo(String texto, int xAdicionalTitulo, int yTitulo) {
		painelTitulo = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
		painelTitulo.setBounds(((largura - 380) / 2) + xAdicionalTitulo, yTitulo, 380, 60);
		painelTitulo.setBackground(Cores.DOURADO);
		painelTitulo.setOpaque(true);

		JLabel lblTitulo = new JLabel(texto);
		lblTitulo.setFont(new Font(FONTE, Font.BOLD, 34));
		lblTitulo.setForeground(Cores.MARROM_ESCURO);
		lblTitulo.setVerticalAlignment(JLabel.CENTER);
		painelTitulo.add(lblTitulo);
		add(painelTitulo);
	}

	protected void rodape() {
		painelRodape = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
		painelRodape.setOpaque(true);
		painelRodape.setBackground(Cores.MARROM_CLARO);
		painelRodape.setBounds(0, altura - 60, largura, 60);
		add(painelRodape);
	}

	protected JLabel aviso(String texto, int y) {
		return aviso(texto, 20, y);
	}

	protected JLabel aviso(String texto, int x, int y) {
		JLabel l = new JLabel(texto, SwingConstants.CENTER);
		l.setFont(new Font(FONTE, Font.PLAIN, 14));
		l.setForeground(Cores.DOURADO);
		l.setBounds(x, y, largura - 40, 22);
		add(l);
		return l;
	}

	protected JLabel rotulo(String texto, int y) {
		JLabel l = new JLabel(texto);
		l.setFont(new Font(FONTE, Font.PLAIN, 18));
		l.setForeground(Cores.DOURADO);
		l.setBounds(60, y, largura - 120, 24);
		add(l);
		return l;
	}

	protected JTextField campoTexto(int y) {
		JTextField c = new JTextField();
		c.setFont(new Font(FONTE, Font.PLAIN, 16));
		c.setBounds(60, y, largura - 120, 32);
		add(c);
		return c;
	}

	protected JPasswordField campoSenha(int y) {
		JPasswordField c = new JPasswordField();
		c.setFont(new Font(FONTE, Font.PLAIN, 16));
		c.setBounds(60, y, largura - 120, 32);
		add(c);
		return c;
	}

	protected JButton botaoRodape(String texto, int larguraBotao, boolean principal) {
		JButton b = new JButton(texto);
		b.setFont(new Font(FONTE, Font.PLAIN, 18));
		b.setPreferredSize(new Dimension(larguraBotao, 50));
		b.setBackground(Cores.DOURADO);
		if (principal) {
			b.setForeground(Cores.VERMELHO_ESCURO);
		}
		b.setOpaque(true);
		painelRodape.add(b);
		return b;
	}
}
