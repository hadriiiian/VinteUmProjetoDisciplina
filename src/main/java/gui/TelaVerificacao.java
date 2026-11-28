package gui;

import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import logica.AuthException;
import logica.AuthService;
import modelo.Usuario;

public class TelaVerificacao extends TelaPadrao {

	private static final long serialVersionUID = 1L;

	public enum Modo {
		CADASTRO,
		RECUPERACAO
	}

	private final String email;
	private final Modo modo;

	private JTextField txtCodigo;
	private JButton btnConfirmar;
	private JButton btnCancelar;

	public TelaVerificacao(AuthService auth, TelaLogin login, String email, Modo modo) {
		super(auth, login, "Verificação", 520, 340);
		this.email = email;
		this.modo = modo;

		rotulos();
		campos();
		botoes();
		eventos();
	}

	private void rotulos() {
		aviso("Enviamos um código de 6 dígitos para:", 98);
		aviso(email, 122);
		rotulo("Código", 160).setHorizontalAlignment(SwingConstants.CENTER);
	}

	private void campos() {
		txtCodigo = campoTexto(186);
		txtCodigo.setBounds((largura - 200) / 2, 186, 200, 40);
		txtCodigo.setFont(new Font(Font.MONOSPACED, Font.BOLD, 24));
		txtCodigo.setHorizontalAlignment(SwingConstants.CENTER);
	}

	private void botoes() {
		btnConfirmar = botaoRodape("Confirmar", 130, true);
		btnCancelar = botaoRodape("Cancelar", 120, false);

		botaoPrincipal = btnConfirmar;
		getRootPane().setDefaultButton(btnConfirmar);
	}

	private void eventos() {
		btnConfirmar.addActionListener(e -> confirmar());
		btnCancelar.addActionListener(e -> voltarAoLogin(null));
	}

	private void confirmar() {
		String codigo = txtCodigo.getText();
		try {
			if (modo == Modo.CADASTRO) {
				Usuario u = auth.confirmarCadastro(email, codigo);
				info("Conta criada com sucesso!" + (u.isAdmin()
						? "\nComo você é o primeiro usuário do sistema, sua conta é de Admin." : ""));
				voltarAoLogin(u.getNome());
			} else {
				auth.verificarCodigoRecuperacao(email, codigo);
				dispose();
				new TelaNovaSenha(auth, login, email, codigo).setVisible(true);
			}
		} catch (AuthException e) {
			erro(e.getMessage());
		}
	}
}
