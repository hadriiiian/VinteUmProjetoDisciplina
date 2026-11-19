package gui;

import javax.swing.JButton;
import javax.swing.JPasswordField;

import logica.AuthService;

/** Último passo da recuperação: o código já foi conferido na TelaVerificacao e vem junto para cá. */
public class TelaNovaSenha extends TelaBase {

	private static final long serialVersionUID = 1L;

	private final String email;
	private final String codigo;

	private JPasswordField txtSenha;
	private JPasswordField txtSenha2;
	private JButton btnSalvar;
	private JButton btnCancelar;

	public TelaNovaSenha(AuthService auth, TelaLogin login, String email, String codigo) {
		super(auth, login, "Nova senha", 520, 340);
		this.email = email;
		this.codigo = codigo;

		rotulos();
		campos();
		botoes();
		eventos();
	}

	private void rotulos() {
		rotulo("Nova senha (mín. 6 caracteres)", 104);
		rotulo("Repita a nova senha", 174);
	}

	private void campos() {
		txtSenha = campoSenha(130);
		txtSenha2 = campoSenha(200);
	}

	private void botoes() {
		btnSalvar = botaoRodape("Salvar", 110, true);
		btnCancelar = botaoRodape("Cancelar", 120, false);

		botaoPrincipal = btnSalvar;
		getRootPane().setDefaultButton(btnSalvar);
	}

	private void eventos() {
		btnSalvar.addActionListener(e -> salvar());
		btnCancelar.addActionListener(e -> voltarAoLogin(null));
	}

	private void salvar() {
		String senha = new String(txtSenha.getPassword());
		if (!senha.equals(new String(txtSenha2.getPassword()))) {
			erro("As senhas não conferem.");
			return;
		}
		emSegundoPlano(() -> {
			auth.redefinirSenha(email, codigo, senha);
			return null;
		}, v -> {
			info("Senha alterada! Já pode entrar.");
			voltarAoLogin(email); // volta ao login já com o e-mail preenchido
		});
	}
}
