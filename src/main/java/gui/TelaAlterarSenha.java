package gui;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;

import logica.AuthException;
import logica.AuthService;
import modelo.Usuario;

public class TelaAlterarSenha extends TelaBase {

	private static final long serialVersionUID = 1L;

	private final TelaPerfil telaPerfil;
	private final Usuario usuario;

	private JPanel painelMesaFundo;

	private JPasswordField txtSenhaAtual;
	private JPasswordField txtNovaSenha;
	private JPasswordField txtConfirmarSenha;
	private JButton botaoAlterar;
	private JButton botaoVoltar;

	public TelaAlterarSenha(AuthService auth, TelaPerfil telaPerfil, Usuario usuario) {
		super(auth, null, "", 520, 420, false, false, new BorderLayout());
		this.telaPerfil = telaPerfil;
		this.usuario = usuario;
		setTitle("Alterar senha");

		painelMesaFundo = criarPainelMesa(20);
		rotulos();
		campos();
		botoes();
		eventos();
	}

	private void rotulos() {
		criarRotuloMesa(painelMesaFundo, "Alterar senha", 20, 24, 420, 34, 24, Font.BOLD, SwingConstants.CENTER);
		criarRotuloMesa(painelMesaFundo, "Senha atual", 40, 74, 380, 24, 18, Font.PLAIN, SwingConstants.LEFT);
		criarRotuloMesa(painelMesaFundo, "Nova senha (mín. 6 caracteres)", 40, 144, 380, 24, 18, Font.PLAIN, SwingConstants.LEFT);
		criarRotuloMesa(painelMesaFundo, "Confirmar nova senha", 40, 214, 380, 24, 18, Font.PLAIN, SwingConstants.LEFT);
	}

	private void campos() {
		txtSenhaAtual = criarCampoSenhaMesa(100);
		txtNovaSenha = criarCampoSenhaMesa(170);
		txtConfirmarSenha = criarCampoSenhaMesa(240);
	}

	private JPasswordField criarCampoSenhaMesa(int y) {
		JPasswordField c = new JPasswordField();
		c.setFont(new Font(FONTE, Font.PLAIN, 16));
		c.setBounds(40, y, 380, 32);
		painelMesaFundo.add(c);
		return c;
	}

	private void botoes() {
		botaoAlterar = criarBotaoMesa(painelMesaFundo, "Alterar senha", 40, 294, 180);
		botaoVoltar = criarBotaoMesa(painelMesaFundo, "Voltar", 240, 294, 180);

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