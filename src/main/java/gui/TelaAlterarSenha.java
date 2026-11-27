package gui;

import javax.swing.JButton;
import javax.swing.JPasswordField;

import logica.AuthException;
import logica.AuthService;
import modelo.Usuario;

public class TelaAlterarSenha extends TelaBase {

	private static final long serialVersionUID = 1L;

	private final TelaPerfil telaPerfil;
	private final Usuario usuario;

	private JPasswordField txtSenhaAtual;
	private JPasswordField txtNovaSenha;
	private JPasswordField txtConfirmarSenha;
	private JButton botaoAlterar;
	private JButton botaoVoltar;

	public TelaAlterarSenha(AuthService auth, TelaPerfil telaPerfil, Usuario usuario) {
		super(auth, null, "Criação de nova senha", 520, 420);
		this.telaPerfil = telaPerfil;
		this.usuario = usuario;

		rotulos();
		campos();
		botoes();
		eventos();
	}

	private void rotulos() {
		rotulo("Senha atual", 104);
		rotulo("Nova senha (mín. 6 caracteres)", 174);
		rotulo("Confirmar nova senha", 244);
	}

	private void campos() {
		txtSenhaAtual = campoSenha(130);
		txtNovaSenha = campoSenha(200);
		txtConfirmarSenha = campoSenha(270);
	}

	private void botoes() {
		botaoAlterar = botaoRodape("Alterar senha", 170, true);
		botaoVoltar = botaoRodape("Voltar", 110, false);

		botaoPrincipal = botaoAlterar;
		getRootPane().setDefaultButton(botaoAlterar);
	}

	private void eventos() {
		botaoAlterar.addActionListener(e -> alterar());
		botaoVoltar.addActionListener(e -> voltarAoPerfil());
	}

	private void alterar() {
		if (usuario == null) {
			erro("Nenhum usuário carregado.");
			return;
		}
		String senhaAtual = new String(txtSenhaAtual.getPassword());
		String novaSenha = new String(txtNovaSenha.getPassword());
		String confirmar = new String(txtConfirmarSenha.getPassword());
		
		if (!novaSenha.equals(confirmar)) {
			erro("As novas senhas não conferem.");
			return;
		}
		try {
			auth.alterarSenha(usuario, senhaAtual, novaSenha);
			info("Senha alterada com sucesso!");
			voltarAoPerfil();
		} catch (AuthException e) {
			erro(e.getMessage());
		}
	}

	private void voltarAoPerfil() {
		dispose();
		if (telaPerfil != null) {
			telaPerfil.setVisible(true);
		}
	}
	
	protected void aoFecharJanela() {
		if (telaPerfil != null) {
			telaPerfil.setVisible(true);
		}
	}
}