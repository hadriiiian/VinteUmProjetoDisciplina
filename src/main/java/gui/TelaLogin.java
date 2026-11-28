package gui;

import java.awt.EventQueue;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import logica.AuthException;
import logica.AuthService;
import logica.Sessao;
import modelo.Usuario;

public class TelaLogin extends TelaPadrao {

	private static final long serialVersionUID = 1L;

	private final JFrame origem;
	private final Consumer<Usuario> aoEntrar;

	private JLabel lblAviso;
	private JTextField txtUsuario;
	private JPasswordField txtSenha;
	private JButton btnEntrar;
	private JButton btnCadastrar;
	private JButton btnEsqueci;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					TelaLogin frame = new TelaLogin();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public TelaLogin() {
		this(AuthService.padrao(), null, u -> JOptionPane.showMessageDialog(null,
				"Bem-vindo, " + u.getNome() + (u.isAdmin() ? " (ADM)" : "") + "!"));
	}

	public static TelaLogin paraOJogo(JFrame origem) {
		return new TelaLogin(AuthService.padrao(), origem, u -> {
			Sessao.entrar(u);
			if (origem != null) {
				origem.dispose();
			}
			new TelaPrincipalLogada(u);
		});
	}

	public TelaLogin(AuthService auth, JFrame origem, Consumer<Usuario> aoEntrar) {
		super(auth, null, "Entrar", 520, 340);
		this.origem = origem;
		this.aoEntrar = aoEntrar;

		rotulos();
		campos();
		botoes();
		eventos();
		atualizarAviso();
	}

	private void rotulos() {
		lblAviso = aviso("", 92);
		rotulo("Usuário ou e-mail", 118);
		rotulo("Senha", 188);
	}

	private void campos() {
		txtUsuario = campoTexto(144);
		txtSenha = campoSenha(214);
	}

	private void botoes() {
		btnEntrar = botaoRodape("Entrar", 110, true);
		btnCadastrar = botaoRodape("Cadastrar", 130, false);
		btnEsqueci = botaoRodape("Esqueci a senha", 190, false);

		botaoPrincipal = btnEntrar;
		getRootPane().setDefaultButton(btnEntrar);
	}

	private void eventos() {
		btnEntrar.addActionListener(e -> entrar());
		btnCadastrar.addActionListener(e -> abrirCadastro());
		btnEsqueci.addActionListener(e -> abrirEsqueciSenha());
	}

	private void atualizarAviso() {
		lblAviso.setText(auth.isPrimeiroAcesso() ? "Nenhum usuário ainda: a 1ª conta criada será a do ADM." : "");
	}

	private void entrar() {
		String usuario = txtUsuario.getText();
		String senha = new String(txtSenha.getPassword());
		try {
			Usuario u = auth.login(usuario, senha);
			dispose();
			aoEntrar.accept(u);
		} catch (AuthException e) {
			erro(e.getMessage());
		}
	}

	public void abrirCadastro() {
		setVisible(false);
		new TelaCadastro(auth, this).setVisible(true);
	}

	private void abrirEsqueciSenha() {
		setVisible(false);
		new TelaEsqueciSenha(auth, this).setVisible(true);
	}

	public void reexibir(String usuarioParaPreencher) {
		if (usuarioParaPreencher != null) {
			txtUsuario.setText(usuarioParaPreencher);
		}
		txtSenha.setText("");
		atualizarAviso();
		setVisible(true);
	}

	protected void aoFecharJanela() {
		if (origem != null) {
			origem.setVisible(true);
		}
	}
}
