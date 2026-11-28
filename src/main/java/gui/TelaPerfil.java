package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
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
	
	private JPanel painelMesaFundo;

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
	
	private int moverComponentesY = 0;
	private int moverComponentesX = 0;
	
	public TelaPerfil(Usuario usuario) {
		this(AuthService.padrao(), usuario);
	}

	public TelaPerfil(AuthService auth, Usuario usuario) {
		super(auth, null, "", 520, 560, false, false, new BorderLayout());
		this.usuario = usuario;
		mesa();
		rotulos();
		botoes();
		eventos();
		atualizarDados();
		setTitle(String.format("Perfil (%s)", usuario.getNome()));
	}

	private void mesa() {
		int espacoVerde = 20;
		
		JLabel a = new JLabel("a");
		a.setBackground(Cores.VERDE);
		a.setForeground(Cores.VERDE);
		a.setPreferredSize(new Dimension(espacoVerde, espacoVerde));
		add(a, BorderLayout.NORTH);
		
		JLabel b = new JLabel("b");
		b.setBackground(Cores.VERDE);
		b.setForeground(Cores.VERDE);
		b.setPreferredSize(new Dimension(espacoVerde, espacoVerde));
		add(b, BorderLayout.SOUTH);
		
		JLabel c = new JLabel("c");
		c.setBackground(Cores.VERDE);
		c.setForeground(Cores.VERDE);
		c.setPreferredSize(new Dimension(espacoVerde, espacoVerde));
		add(c, BorderLayout.EAST);
		
		JLabel d = new JLabel("d");
		d.setBackground(Cores.VERDE);
		d.setForeground(Cores.VERDE);
		d.setPreferredSize(new Dimension(espacoVerde, espacoVerde));
		add(d, BorderLayout.WEST);
		
		painelMesaFundo = new JPanel(null);
		painelMesaFundo.setBackground(Cores.VERMELHO_CLARO);
		
		bordaMesa(painelMesaFundo);
	}

	private void rotulos() {
		nome = criarRotuloMesa("", 46, 34, 24, Font.BOLD);
		desde = criarRotuloMesa("", 86, 22, 14, Font.PLAIN);
		fichas = criarRotuloMesa("", 118, 26, 18, Font.BOLD);

		vitorias = criarCaixaEstatistica("Vitórias", 32, 164);
		empates = criarCaixaEstatistica("Empates", 170, 164);
		derrotas = criarCaixaEstatistica("Derrotas", 308, 164);
	}

	private JLabel criarRotuloMesa(String texto, int y, int h, int tamanhoFonte, int estilo) {
		JLabel l = new JLabel(texto, SwingConstants.CENTER);
		l.setFont(new Font(FONTE, estilo, tamanhoFonte));
		l.setForeground(Cores.DOURADO);
		l.setBounds(20 + moverComponentesX, y + moverComponentesY, 420, h);
		painelMesaFundo.add(l);
		return l;
	}

	private JLabel criarCaixaEstatistica(String tituloCaixa, int x, int y) {
		JPanel caixa = new JPanel(null);
		caixa.setBounds(x + moverComponentesX, y + moverComponentesY, 120, 85);
		caixa.setBackground(Cores.BORDO);
		painelMesaFundo.add(caixa);

		JLabel lblValor = new JLabel("0", SwingConstants.CENTER);
		lblValor.setFont(new Font(FONTE, Font.BOLD, 28));
		if (tituloCaixa.equals("Vitórias"))
			lblValor.setForeground(Cores.VERDE_CLARO);
		else if (tituloCaixa.equals("Empates"))
			lblValor.setForeground(Cores.CREME);
		else if (tituloCaixa.equals("Derrotas"))
			lblValor.setForeground(Cores.DOURADO_CLARO);
		lblValor.setBounds(0, 10, 120, 36);
		caixa.add(lblValor);

		JLabel lblTitulo = new JLabel(tituloCaixa, SwingConstants.CENTER);
		lblTitulo.setFont(new Font(FONTE, Font.PLAIN, 15));
		lblTitulo.setForeground(Cores.CREME);
		lblTitulo.setBounds(0, 50, 120, 24);
		caixa.add(lblTitulo);

		return lblValor;
	}

	private void botoes() {
		botaoEditarPerfil = criarBotaoCentro("Editar perfil", 40, 274, 180);
		botaoAlterarSenha = criarBotaoCentro("Alterar senha", 240, 274, 180);
		botaoConquistas = criarBotaoCentro("Conquistas", 40, 334, 180);
		botaoHistorico = criarBotaoCentro("Histórico", 240, 334, 180);
		botaoVoltarHome = criarBotaoCentro("Voltar à Home", 140, 410, 180);
		botaoPrincipal = botaoVoltarHome;
	}

	private JButton criarBotaoCentro(String texto, int x, int y, int w) {
		JButton b = new JButton(texto);
		b.setFont(new Font(FONTE, Font.PLAIN, 18));
		b.setBounds(x + moverComponentesX, y + moverComponentesY, w, 44);
		b.setBackground(Cores.DOURADO);
		b.setForeground(Cores.MARROM_ESCURO);
		b.setOpaque(true);
		painelMesaFundo.add(b);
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
	
	public static void main(String[] args) {
		Usuario u = new Usuario(1, "João Silva", "joao.silva@email.com", 12, 8, 5, 250, "15/03/2025", "hash_senha_teste");
		new TelaPerfil(u).setVisible(true);
	}
}