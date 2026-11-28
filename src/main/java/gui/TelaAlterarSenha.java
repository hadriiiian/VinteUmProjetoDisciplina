package gui;

import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;

import logica.AuthException;
import logica.AuthService;
import modelo.Usuario;

public class TelaAlterarSenha extends TelaMesa {

	private static final long serialVersionUID = 1L;

	private final TelaPerfil telaPerfil;
	private final Usuario usuario;

	private JPasswordField txtSenhaAtual;
	private JPasswordField txtNovaSenha;
	private JPasswordField txtConfirmarSenha;
	private JButton botaoAlterar;
	private JButton botaoVoltar;

	public TelaAlterarSenha(AuthService auth, TelaPerfil telaPerfil, Usuario usuario) {
		super(auth, "Alterar senha", 520, 420);
		this.telaPerfil = telaPerfil;
		this.usuario = usuario;

		rotulos();
		campos();
		botoes();
		eventos();
	}

	private void rotulos() {
		rotuloMesa("Alterar senha", 20, 24, 420, 34, 24, Font.BOLD, SwingConstants.CENTER);
		rotuloMesa("Senha atual", 40, 74, 380, 24, 18, Font.PLAIN, SwingConstants.LEFT);
		rotuloMesa("Nova senha (mín. 6 caracteres)", 40, 144, 380, 24, 18, Font.PLAIN, SwingConstants.LEFT);
		rotuloMesa("Confirmar nova senha", 40, 214, 380, 24, 18, Font.PLAIN, SwingConstants.LEFT);
	}

	private void campos() {
		txtSenhaAtual = campoSenhaMesa(100);
		txtNovaSenha = campoSenhaMesa(170);
		txtConfirmarSenha = campoSenhaMesa(240);
	}

	private JPasswordField campoSenhaMesa(int y) {
		JPasswordField c = new JPasswordField();
		c.setFont(new Font(FONTE, Font.PLAIN, 16));
		c.setBounds(40, y, 380, 32);
		painelMesaFundo.add(c);
		return c;
	}

	private void botoes() {
		botaoAlterar = botaoMesa("Alterar senha", 40, 294, 180);
		botaoVoltar = botaoMesa("Voltar", 240, 294, 180);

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
	
	public static void main(String[] args) {
		new TelaAlterarSenha(null, null, null).setVisible(true);
	}
}