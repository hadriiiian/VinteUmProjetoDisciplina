package gui;

import javax.swing.JButton;
import javax.swing.JTextField;

import logica.AuthException;
import logica.AuthService;

public class TelaEsqueciSenha extends TelaPadrao {

	private static final long serialVersionUID = 1L;

	private JTextField txtEmail;
	private JButton btnEnviar;
	private JButton btnVoltar;

	public TelaEsqueciSenha(AuthService auth, TelaLogin login) {
		super(auth, login, "Esqueci a senha", 520, 300);

		rotulos();
		campos();
		botoes();
		eventos();
	}

	private void rotulos() {
		aviso("Vamos enviar um código para o e-mail da sua conta.", 98);
		rotulo("E-mail", 128);
	}

	private void campos() {
		txtEmail = campoTexto(154);
	}

	private void botoes() {
		btnEnviar = botaoRodape("Enviar código", 170, true);
		btnVoltar = botaoRodape("Voltar", 110, false);

		botaoPrincipal = btnEnviar;
		getRootPane().setDefaultButton(btnEnviar);
	}

	private void eventos() {
		btnEnviar.addActionListener(e -> enviarCodigo());
		btnVoltar.addActionListener(e -> voltarAoLogin(null));
	}

	private void enviarCodigo() {
		String email = txtEmail.getText();
		try {
			auth.solicitarRecuperacao(email);
			dispose();
			new TelaVerificacao(auth, login, email, TelaVerificacao.Modo.RECUPERACAO).setVisible(true);
		} catch (AuthException e) {
			erro(e.getMessage());
		}
	}
}
