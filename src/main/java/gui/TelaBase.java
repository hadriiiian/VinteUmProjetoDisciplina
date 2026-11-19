package gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;

import logica.AuthException;
import logica.AuthService;

/**
 * Base das telas de autenticação (Login, Cadastro, Verificação, Esqueci a senha e Nova senha).
 * Usa as mesmas cores e fontes das telas principais (TelaPrincipal): fundo verde, título dourado,
 * rodapé marrom com os botões e a fonte "Henny Penny". Não usa imagens.
 *
 * Cada tela filha monta o que é dela nos métodos rotulos(), campos(), botoes() e eventos(),
 * chamados pelo construtor.
 *
 * Navegação: o login fica escondido enquanto outra tela está aberta. Quem termina o fluxo chama
 * voltarAoLogin(); quem só avança para a próxima tela chama dispose() (sem reexibir o login).
 */
public abstract class TelaBase extends JFrame {

	private static final long serialVersionUID = 1L;

	// paleta igual à da TelaPrincipal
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

	protected JPanel pTitulo;
	protected JPanel pRodape;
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

	// ------------------------------------------------------------ estrutura da janela

	protected void desenhar() {
		setTitle("BlackJack");
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setResizable(false);
		getContentPane().setPreferredSize(new Dimension(largura, altura));
		getContentPane().setBackground(VERDE);
		setLayout(null);
		pack();
		setLocationRelativeTo(null);
	}

	protected void titulo(String texto) {
		pTitulo = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
		pTitulo.setBounds((largura - 380) / 2, 20, 380, 60);
		pTitulo.setBackground(DOURADO);
		pTitulo.setOpaque(true);

		JLabel lblTitulo = new JLabel(texto);
		lblTitulo.setFont(new Font(FONTE, Font.BOLD, 34));
		lblTitulo.setForeground(MARROM_ESCURO);
		lblTitulo.setVerticalAlignment(JLabel.CENTER);
		pTitulo.add(lblTitulo);
		add(pTitulo);
	}

	protected void rodape() {
		pRodape = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
		pRodape.setOpaque(true);
		pRodape.setBackground(MARROM_RODAPE);
		pRodape.setBounds(0, altura - 60, largura, 60);
		add(pRodape);
	}

	/** Fechar pelo X de uma tela filha também devolve o usuário ao login. */
	protected void fechamento() {
		addWindowListener(new WindowAdapter() {
			@Override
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

	// ---- fábricas de componentes

	/** Texto de aviso centralizado, em dourado. */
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

	/** Campo de texto em y (a posição do campo, não a do rótulo). */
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

	/** Botão do rodapé, no mesmo estilo dos botões da TelaPrincipal (dourado; o principal com letra vermelha). */
	protected JButton botaoRodape(String texto, int larguraBotao, boolean principal) {
		JButton b = new JButton(texto);
		b.setFont(new Font(FONTE, Font.PLAIN, 18));
		b.setPreferredSize(new Dimension(larguraBotao, 50));
		b.setBackground(DOURADO);
		if (principal) {
			b.setForeground(VERMELHO);
		}
		b.setOpaque(true);
		pRodape.add(b);
		return b;
	}

	// --- navegação e mensagens

	/** Fecha esta tela e mostra o login (opcionalmente já com o usuário preenchido). */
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

	
	protected <T> void emSegundoPlano(Callable<T> tarefa, Consumer<T> sucesso) {
		if (botaoPrincipal != null) botaoPrincipal.setEnabled(false);
		new SwingWorker<T, Void>() {
			@Override
			protected T doInBackground() throws Exception {
				return tarefa.call();
			}

			@Override
			protected void done() {
				if (botaoPrincipal != null) botaoPrincipal.setEnabled(true);
				try {
					sucesso.accept(get());
				} catch (ExecutionException e) {
					Throwable causa = e.getCause();
					erro(causa instanceof AuthException ? causa.getMessage() : "Erro inesperado: " + causa);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
			}
		}.execute();
	}
}
