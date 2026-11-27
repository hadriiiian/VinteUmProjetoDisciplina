package gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import logica.AuthService;

public abstract class TelaBase extends JFrame {

	private static final long serialVersionUID = 1L;

	protected static final Color VERDE = new Color(0x35644C);
	protected static final Color DOURADO = new Color(0xFFD54F);
	protected static final Color VERMELHO = new Color(0xB5133A);
	protected static final Color MARROM_ESCURO = new Color(0x33220D);
	protected static final Color MARROM_RODAPE = new Color(0x502E1D);
	protected static final String FONTE = "Henny Penny";

	protected final AuthService auth;
	protected final TelaLogin login; // null na própria TelaLogin
	protected final int largura;
	protected final int altura;

	protected JPanel painelTitulo;
	protected JPanel painelRodape;
	protected JButton botaoPrincipal; // desabilitado enquanto uma tarefa em segundo plano roda

	protected TelaBase(AuthService auth, TelaLogin login, String titulo, int largura, int altura) {
		this.auth = auth;
		this.login = login;
		this.largura = largura;
		this.altura = altura;

		desenhar();
		titulo(titulo);
		rodape();
		fechamento();
	}

	protected void desenhar() {
		setTitle("BlackJack");
		setDefaultCloseOperation(DISPOSE_ON_CLOSE); // aq fecha apenas a janela, não matando o programa.
		setResizable(false);
		getContentPane().setPreferredSize(new Dimension(largura, altura));
		getContentPane().setBackground(VERDE);
		setLayout(null);
		pack();
		setLocationRelativeTo(null);
	}

	protected void titulo(String texto) {
		painelTitulo = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
		painelTitulo.setBounds((largura - 380) / 2, 20, 380, 60);
		painelTitulo.setBackground(DOURADO);
		painelTitulo.setOpaque(true);

		JLabel lblTitulo = new JLabel(texto);
		lblTitulo.setFont(new Font(FONTE, Font.BOLD, 34));
		lblTitulo.setForeground(MARROM_ESCURO);
		lblTitulo.setVerticalAlignment(JLabel.CENTER);
		painelTitulo.add(lblTitulo);
		add(painelTitulo);
	}

	protected void rodape() {
		painelRodape = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
		painelRodape.setOpaque(true);
		painelRodape.setBackground(MARROM_RODAPE);
		painelRodape.setBounds(0, altura - 60, largura, 60);
		add(painelRodape);
	}

	// fechar pelo x de uma tela filha também devolve o usuário ao login.
	protected void fechamento() {
		addWindowListener(new WindowAdapter() {
			public void windowClosing(WindowEvent e) {
				aoFecharJanela();
			}
		});
	}

	protected void aoFecharJanela() {
		if (login != null) {
			login.reexibir(null);
		}
	}

	// texto de aviso centralizado em dourado
	protected JLabel aviso(String texto, int y) {
		JLabel l = new JLabel(texto, SwingConstants.CENTER);
		l.setFont(new Font(FONTE, Font.PLAIN, 14));
		l.setForeground(DOURADO);
		l.setBounds(20, y, largura - 40, 22);
		add(l);
		return l;
	}

	protected JLabel rotulo(String texto, int y) {
		JLabel l = new JLabel(texto);
		l.setFont(new Font(FONTE, Font.PLAIN, 18));
		l.setForeground(DOURADO);
		l.setBounds(60, y, largura - 120, 24);
		add(l);
		return l;
	}

	// campo de texto em y (a posição do campo nao a do rotulo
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

	// botao do rodape
	protected JButton botaoRodape(String texto, int larguraBotao, boolean principal) {
		JButton b = new JButton(texto);
		b.setFont(new Font(FONTE, Font.PLAIN, 18));
		b.setPreferredSize(new Dimension(larguraBotao, 50));
		b.setBackground(DOURADO);
		if (principal) {
			b.setForeground(VERMELHO);
		}
		b.setOpaque(true);
		painelRodape.add(b);
		return b;
	}

	//fecha essa tela e mostra o login (opcionalmente jas com o usuario preenchido)
	protected void voltarAoLogin(String usuarioParaPreencher) {
		dispose();
		login.reexibir(usuarioParaPreencher);
	}

	protected void erro(String msg) {
		JOptionPane.showMessageDialog(this, msg, "Atenção", JOptionPane.WARNING_MESSAGE); // centralizada em cima da janela atual.
	}

	protected void info(String msg) {
		JOptionPane.showMessageDialog(this, msg);
	}
}
