package gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JTextField;

import logica.AuthException;
import logica.AuthService;
import modelo.Usuario;

public class TelaEditarPerfil extends TelaBase {

	private static final long serialVersionUID = 1L;

	private final TelaPerfil telaPerfil;
	private final Usuario usuario;

	private JTextField txtNome;
	private JButton botaoSalvar;
	private JButton botaoAlterarFoto;
	private JButton botaoVoltar;

	public TelaEditarPerfil(AuthService auth, TelaPerfil telaPerfil, Usuario usuario) {
		super(auth, null, "Editar perfil", 520, 420);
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

		aviso("Jogador desde " + data + "  |  " + fichas + " fichas:", 95);
		if (usuario != null) {
			aviso("Vitórias: " + usuario.getVitorias()
					+ "  Empates: " + usuario.getEmpates()
					+ "  Derrotas: " + usuario.getDerrotas(), 122);
		}
		rotulo("Nome de usuário", 165);
	}

	private void campos() {
		txtNome = campoTexto(195);
		if (usuario != null && usuario.getNome() != null) {
			txtNome.setText(usuario.getNome());
		}
	}

	private void botoes() {
		botaoSalvar = botaoRodape("Salvar", 120, true);
		botaoAlterarFoto = botaoRodape("Alterar foto", 140, false);
		botaoVoltar = botaoRodape("Voltar", 110, false);

		botaoPrincipal = botaoSalvar;
		getRootPane().setDefaultButton(botaoSalvar);
	}

	private void eventos() {
		
		botaoSalvar.addActionListener(new ActionListener() {
		    public void actionPerformed(ActionEvent e) {
		        salvar();
		    }
		});
		
		botaoAlterarFoto.addActionListener(new ActionListener() {
		    public void actionPerformed(ActionEvent e) {
		    	info("Alterar foto em breve!");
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
}