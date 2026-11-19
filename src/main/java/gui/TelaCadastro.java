package gui;

import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import logica.AuthService;

public class TelaCadastro extends TelaBase {

	private static final long serialVersionUID = 1L;

	private JTextField txtNome;
	private JTextField txtEmail;
	private JPasswordField txtSenha;
	private JPasswordField txtSenha2;
	private JButton btnCadastrar;
	private JButton btnVoltar;

	public TelaCadastro(AuthService auth, TelaLogin login) {
		super(auth, login, "Criar conta", 520, 480);

		rotulos();
		campos();
		botoes();
		eventos();
	}

	private void rotulos() {
		if (auth.isPrimeiroAcesso()) {
			aviso("Você será o primeiro usuário: sua conta será a de ADMINISTRADOR.", 92);
		}
		rotulo("Nome de usuário", 118);
		rotulo("E-mail", 188);
		rotulo("Senha (mín. 6 caracteres)", 258);
		rotulo("Repita a senha", 328);
	}

	private void campos() {
		txtNome = campoTexto(144);
		txtEmail = campoTexto(214);
		txtSenha = campoSenha(284);
		txtSenha2 = campoSenha(354);
	}

	private void botoes() {
		btnCadastrar = botaoRodape("Cadastrar", 130, true);
		btnVoltar = botaoRodape("Voltar", 110, false);

		botaoPrincipal = btnCadastrar;
		getRootPane().setDefaultButton(btnCadastrar);
	}

	private void eventos() {
		btnCadastrar.addActionListener(e -> cadastrar());
		btnVoltar.addActionListener(e -> voltarAoLogin(null));
	}

	private void cadastrar() {
		String nome = txtNome.getText();
		String email = txtEmail.getText();
		String senha = new String(txtSenha.getPassword());
		if (!senha.equals(new String(txtSenha2.getPassword()))) {
			erro("As senhas não conferem.");
			return;
		}
		emSegundoPlano(() -> {
			auth.iniciarCadastro(nome, email, senha); // valida tudo e envia o código por e-mail
			return null;
		}, v -> {
			dispose();
			new TelaVerificacao(auth, login, email, TelaVerificacao.Modo.CADASTRO).setVisible(true);
		});
	}
}
