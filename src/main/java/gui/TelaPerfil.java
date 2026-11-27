package gui;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import logica.AuthService;
import modelo.Usuario;

public class TelaPerfil extends TelaBase {

	private static final long serialVersionUID = 1L;

	private final Usuario usuario;

	private JLabel nome;
	private JLabel desde;
	private JLabel fichas;
	private JLabel vitorias;
	private JLabel empates;
	private JLabel derrotas;

	private JButton botaoEditarPerfil;
	private JButton botaoAlterarSenha;
	private JButton botaoConquistas;
	private JButton botaoHistorico;
	private JButton botaoVoltarHome;
	
	public TelaPerfil(Usuario usuario) {
		this(AuthService.padrao(), usuario);
	}

	public TelaPerfil(AuthService auth, Usuario usuario) {
		super(auth, null, "Perfil", 520, 560);
		this.usuario = usuario;

		rotulos();
		botoes();
		eventos();
		atualizarDados();
	}

	private void rotulos() {
		nome = aviso("", 95);
		nome.setFont(new Font(FONTE, Font.BOLD, 24));
		nome.setBounds(20, 95, largura - 40, 30);

		desde = aviso("", 128);
		fichas = aviso("", 156);
		fichas.setFont(new Font(FONTE, Font.BOLD, 18));

		vitorias = criarCaixaEstatistica("Vitórias", 45, 195);
		empates = criarCaixaEstatistica("Empates", 195, 195);
		derrotas = criarCaixaEstatistica("Derrotas", 345, 195);
	}

	private JLabel criarCaixaEstatistica(String tituloCaixa, int x, int y) {
		JPanel caixa = new JPanel(null);
		caixa.setBounds(x, y, 130, 85);
		caixa.setBackground(MARROM_ESCURO);
		add(caixa);

		JLabel lblValor = new JLabel("0", SwingConstants.CENTER);
		lblValor.setFont(new Font(FONTE, Font.BOLD, 28));
		lblValor.setForeground(DOURADO);
		lblValor.setBounds(0, 10, 130, 36);
		caixa.add(lblValor);

		JLabel lblTitulo = new JLabel(tituloCaixa, SwingConstants.CENTER);
		lblTitulo.setFont(new Font(FONTE, Font.PLAIN, 15));
		lblTitulo.setForeground(DOURADO);
		lblTitulo.setBounds(0, 50, 130, 24);
		caixa.add(lblTitulo);

		return lblValor;
	}

	private void botoes() {
		botaoEditarPerfil = criarBotaoCentro("Editar perfil", 60, 305, 185);
		botaoAlterarSenha = criarBotaoCentro("Alterar senha", 275, 305, 185);
		botaoConquistas = criarBotaoCentro("Conquistas", 60, 365, 185);
		botaoHistorico = criarBotaoCentro("Histórico", 275, 365, 185);

		botaoVoltarHome = botaoRodape("Voltar à Home", 190, true);
		botaoPrincipal = botaoVoltarHome;
	}

	private JButton criarBotaoCentro(String texto, int x, int y, int w) {
		JButton b = new JButton(texto);
		b.setFont(new Font(FONTE, Font.PLAIN, 18));
		b.setBounds(x, y, w, 44);
		b.setBackground(DOURADO);
		b.setForeground(MARROM_ESCURO);
		b.setOpaque(true);
		add(b);
		return b;
	}

	private void eventos() {
		botaoEditarPerfil.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				setVisible(false);
				new TelaEditarPerfil(auth, TelaPerfil.this, usuario).setVisible(true);
			}
		});
		
		botaoAlterarSenha.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				setVisible(false);
				new TelaAlterarSenha(auth, TelaPerfil.this, usuario).setVisible(true);
			}
		});
		
		botaoConquistas.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				info("Tela de Conquistas em breve!");
			}
		});
		
		botaoHistorico.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				info("Tela de Histórico em breve!");
			}
		});
		
		botaoVoltarHome.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				voltarHome();
			}
		});
	}

	public void atualizarDados() {
		if (usuario == null) return;

		String nome = usuario.getNome() != null ? usuario.getNome() : "o nome não foi informado";
		String data = usuario.getDataCadastro() != null ? usuario.getDataCadastro() : "-";

		this.nome.setText(nome);
		desde.setText("Jogador desde " + data);
		fichas.setText(usuario.getFichas() + " fichas");
		vitorias.setText(String.valueOf(usuario.getVitorias()));
		empates.setText(String.valueOf(usuario.getEmpates()));
		derrotas.setText(String.valueOf(usuario.getDerrotas()));
	}

	private void voltarHome() {
		dispose();
		new TelaPrincipalLogada(usuario);
	}

	protected void aoFecharJanela() {
		new TelaPrincipalLogada(usuario);
	}
}