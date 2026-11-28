package gui;

import java.awt.Dimension;
import java.awt.LayoutManager;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URL;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

import logica.AuthService;

public abstract class TelaBase extends JFrame {

	private static final long serialVersionUID = 1L;

	protected static final String FONTE = "Henny Penny";

	protected final AuthService auth;
	protected final TelaLogin login; // null quando não veio do fluxo de login
	protected final int largura;
	protected final int altura;
	private final LayoutManager layout;

	protected JButton botaoPrincipal; // desabilitado enquanto uma tarefa em segundo plano roda

	protected TelaBase(AuthService auth, TelaLogin login, int largura, int altura, LayoutManager layout) {
		this.auth = auth;
		this.login = login;
		this.largura = largura;
		this.altura = altura;
		this.layout = layout;

		desenhar();
		fechamento();
	}

	protected void desenhar() {
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setResizable(false);
		getContentPane().setPreferredSize(new Dimension(largura, altura));
		getContentPane().setBackground(Cores.VERDE);
		setLayout(layout);
		URL url = getClass().getResource("/icone_vinteum_transparente.png");
		if (url != null) {
			setIconImage(new ImageIcon(url).getImage());
		}
		pack();
		setLocationRelativeTo(null);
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

	// fecha essa tela e mostra o login (opcionalmente já com o usuário preenchido)
	protected void voltarAoLogin(String usuarioParaPreencher) {
		dispose();
		login.reexibir(usuarioParaPreencher);
	}

	protected void erro(String msg) {
		JOptionPane.showMessageDialog(this, msg, "Atenção", JOptionPane.WARNING_MESSAGE);
	}

	protected void info(String msg) {
		JOptionPane.showMessageDialog(this, msg);
	}
}
