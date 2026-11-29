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

public class TelaOutroPerfil extends TelaMesa {

	private static final long serialVersionUID = 1L;

	private final Usuario usuario;

	private JLabel nome;
	private JLabel desde;
	private JLabel fichas;
	private JLabel vitorias;
	private JLabel empates;
	private JLabel derrotas;

//	private JButton botaoConquistas;
	private JButton botaoHistorico;
	private JButton botaoVoltarHome;
	private JButton botaoAvisos;
	
	private int moverComponentesY = 0;
	private int moverComponentesX = 0;
	
	public TelaOutroPerfil(Usuario usuario) {
		this(AuthService.padrao(), usuario);
	}

	public TelaOutroPerfil(AuthService auth, Usuario usuario) {
		super(auth, usuario != null ? String.format("Perfil (%s)", usuario.getNome()) : "Perfil", 520, 420);
		this.usuario = usuario;
		rotulos();
		botoes();
		eventos();
		atualizarDados();
	}

	private void rotulos() {
		nome = rotuloLinha("", 46, 34, 24, Font.BOLD);
		desde = rotuloLinha("", 86, 22, 14, Font.PLAIN);
		fichas = rotuloLinha("", 118, 26, 18, Font.BOLD);

		vitorias = criarCaixaEstatistica("Vitórias", 32, 164);
		empates = criarCaixaEstatistica("Empates", 170, 164);
		derrotas = criarCaixaEstatistica("Derrotas", 308, 164);
	}

	private JLabel rotuloLinha(String texto, int y, int h, int tamanhoFonte, int estilo) {
		return rotuloMesa(texto, 20 + moverComponentesX, y + moverComponentesY, 420, h,
				tamanhoFonte, estilo, SwingConstants.CENTER);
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
//		botaoConquistas = botaoMesa("Conquistas", 40 + moverComponentesX, 318 + moverComponentesY, 180); //pro botao de conquista
		botaoHistorico = botaoMesa("Histórico", 240 + moverComponentesX, 268 + moverComponentesY, 180);
//		botaoAvisos = botaoMesa("Avisos", 140 + moverComponentesX, 372 + moverComponentesY, 180);  //pro botao de conquista
		botaoAvisos = botaoMesa("Avisos", 40 + moverComponentesX, 268 + moverComponentesY, 180);
//		botaoVoltarHome = botaoMesa("Voltar à Home", 140 + moverComponentesX, 428 + moverComponentesY, 180);  //pro botao de conquista
	}

	private void eventos() {
				
//		botaoConquistas.addActionListener(new ActionListener() {  //pro botao de conquista
//			public void actionPerformed(ActionEvent e) {
//				info("Tela de Conquistas em breve!");
//			}
//		});
		
		botaoHistorico.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new TelaHistoricoUsuario(usuario).setVisible(true);
			}
		});
					
		botaoAvisos.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new TelaAvisosUsuario(usuario).setVisible(true);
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
}