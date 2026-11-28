package gui;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import logica.AuthException;
import logica.AuthService;
import modelo.Usuario;

public class TelaEditarPerfil extends TelaMesa {

	private static final long serialVersionUID = 1L;

	private final TelaPerfil telaPerfil;
	private final Usuario usuario;
	
	private JTextField txtNome;
	private JButton botaoSalvar;
	private JButton botaoVoltar;

	public TelaEditarPerfil(AuthService auth, TelaPerfil telaPerfil, Usuario usuario) {
		super(auth, "Editar perfil", 520, 420);
		this.telaPerfil = telaPerfil;
		this.usuario = usuario;

		rotulos();
		campos();
		botoes();
		eventos();
	}

	private void rotulos() {
		String data = (usuario != null && usuario.getDataCadastro() != null) ? usuario.getDataCadastro() : "não informada";
		int fichas = usuario != null ? usuario.getFichas() : 0;

		rotuloMesa("Editar perfil", 20, 26, 420, 34, 24, Font.BOLD, SwingConstants.CENTER);
		rotuloMesa("Jogador desde " + data + "  |  " + fichas + " fichas",
				20, 68, 420, 22, 14, Font.PLAIN, SwingConstants.CENTER);
		if (usuario != null) {
			rotuloMesa(
					"Vitórias: " + usuario.getVitorias() + "  Empates: " + usuario.getEmpates() + "  Derrotas: " + usuario.getDerrotas(),
					20, 94, 420, 22, 14, Font.PLAIN, SwingConstants.CENTER);
		}
		rotuloMesa("Nome de usuário", 40, 142, 380, 24, 18, Font.PLAIN, SwingConstants.LEFT);
	}

	private void campos() {
		txtNome = new JTextField();
		txtNome.setFont(new Font(FONTE, Font.PLAIN, 16));
		txtNome.setBounds(40, 172, 380, 32);
		painelMesaFundo.add(txtNome);
		if (usuario != null && usuario.getNome() != null) {
			txtNome.setText(usuario.getNome());
		}
	}

	private void botoes() {
		botaoSalvar = botaoMesa("Salvar", 140, 230, 180);
		botaoVoltar = botaoMesa("Voltar", 140, 290, 180);

		botaoPrincipal = botaoSalvar;
		getRootPane().setDefaultButton(botaoSalvar);
	}

	private void eventos() {
		
		botaoSalvar.addActionListener(new ActionListener() {
		    public void actionPerformed(ActionEvent e) {
		        salvar();
		    }
		});
		
		botaoVoltar.addActionListener(new ActionListener() {
		    public void actionPerformed(ActionEvent e) {
		    	voltarAoPerfil();
		    }
		});
		
	}

	private void salvar() {
		if (usuario == null) {
			erro("Nenhum usuário carregado.");
			return;
		}
		String novoNome = txtNome.getText();
		try {
			auth.alterarNome(usuario, novoNome);
			info("Perfil atualizado com sucesso!");
			voltarAoPerfil();
		} catch (AuthException e) {
			erro(e.getMessage());
		}
	}

	private void voltarAoPerfil() {
		dispose();
		if (telaPerfil != null) {
			telaPerfil.atualizarDados();
			telaPerfil.setVisible(true);
		}
	}

	protected void aoFecharJanela() {
		if (telaPerfil != null) {
			telaPerfil.atualizarDados();
			telaPerfil.setVisible(true);
		}
	}
	
	public static void main(String[] args) {
		new TelaEditarPerfil(null, null, null).setVisible(true);
	}
}