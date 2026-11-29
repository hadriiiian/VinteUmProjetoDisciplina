package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Cursor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URL;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import logica.Sessao;
import modelo.Usuario;

public class TelaPainelAdmin extends JFrame {
	private static final long serialVersionUID = 1L;

	protected int wTitulo = 400;
	protected int hTitulo = 75;
	protected int wJanela = 750;
	protected int hJanela = 550;

	protected JPanel pTexto;
	protected JPanel pTitulo;
	protected JPanel pAssistente;
	
	protected JPanel pGrid;
	protected JPanel pGerenciador;
	protected JPanel pRank;
	protected JPanel pAvisos;
	protected JPanel pHistorico;

	private final Usuario usuario;

	public TelaPainelAdmin() {
		this(Sessao.getUsuario());
	}

	public TelaPainelAdmin(Usuario usuario) {
		this.usuario = usuario;
		desenhar();
		titulo(150, 10);
		paineis();
		labels();
		botoes();
		setVisible(true);
	}

	protected void paineis() {
		pGrid = new JPanel(new GridLayout(2, 2, 20, 20));
		pGrid.setBounds(39 , ((hTitulo + 12) + 10) + 32, wJanela - 85, (hJanela - ((hTitulo + 12) + 10)) - 106);
		pGrid.setBackground(Cores.VERDE_ESCURO);
//		pGrid.setBackground(Color.GRAY);
		
		//mesinha 1
		pGerenciador = new JPanel(new BorderLayout());
		pGerenciador.setBackground(Cores.VERMELHO_CLARO);
		
		bordaMesa(pGrid, pGerenciador);
		
		//mesinha 2
		pRank = new JPanel(new BorderLayout());
		pRank.setBackground(Cores.VERMELHO_CLARO);
		bordaMesa(pGrid, pRank);
		
		//mesinha 3
		pAvisos = new JPanel(new BorderLayout());
		pAvisos.setBackground(Cores.VERMELHO_CLARO);
		bordaMesa(pGrid, pAvisos);
		
		//mesinha 4
		pHistorico = new JPanel(new BorderLayout());
		pHistorico.setBackground(Cores.VERMELHO_CLARO);
		bordaMesa(pGrid, pHistorico);
		
		add(pGrid);
	}

	private void bordaMesa(JPanel grid, JPanel painelDoBotao) {
		JPanel pBordaEscura = new JPanel(new BorderLayout());
		pBordaEscura.setBackground(Cores.MARROM_ESCURO);
		
		JPanel pBordaClara = new JPanel(new BorderLayout());
		pBordaClara.setBackground(Cores.MARROM_CLARO);
		pBordaEscura.add(pBordaClara, BorderLayout.CENTER);
		
		JLabel a = new JLabel("a");
		a.setBackground(Cores.MARROM_ESCURO);
		a.setForeground(Cores.MARROM_ESCURO);
		a.setPreferredSize(new Dimension(5, 5));
		pBordaEscura.add(a, BorderLayout.NORTH);
		
		JLabel b = new JLabel("b");
		b.setBackground(Cores.MARROM_ESCURO);
		b.setForeground(Cores.MARROM_ESCURO);
		b.setPreferredSize(new Dimension(5, 5));
		pBordaEscura.add(b, BorderLayout.SOUTH);
		
		JLabel c = new JLabel("c");
		c.setBackground(Cores.MARROM_ESCURO);
		c.setForeground(Cores.MARROM_ESCURO);
		c.setPreferredSize(new Dimension(5, 5));
		pBordaEscura.add(c, BorderLayout.EAST);
		
		JLabel d = new JLabel("d");
		d.setBackground(Cores.MARROM_ESCURO);
		d.setForeground(Cores.MARROM_ESCURO);
		d.setPreferredSize(new Dimension(5, 5));
		pBordaEscura.add(d, BorderLayout.WEST);

		pBordaClara.add(painelDoBotao, BorderLayout.CENTER);
		
		JLabel aa = new JLabel("a");
		aa.setBackground(Cores.MARROM_CLARO);
		aa.setForeground(Cores.MARROM_CLARO);
		aa.setPreferredSize(new Dimension(5, 5));
		pBordaClara.add(aa, BorderLayout.NORTH);
		
		JLabel bb = new JLabel("b");
		bb.setBackground(Cores.MARROM_CLARO);
		bb.setForeground(Cores.MARROM_CLARO);
		bb.setPreferredSize(new Dimension(5, 5));
		pBordaClara.add(bb, BorderLayout.SOUTH);
		
		JLabel cc = new JLabel("c");
		cc.setBackground(Cores.MARROM_CLARO);
		cc.setForeground(Cores.MARROM_CLARO);
		cc.setPreferredSize(new Dimension(5, 5));
		pBordaClara.add(cc, BorderLayout.EAST);
		
		JLabel dd = new JLabel("d");
		dd.setBackground(Cores.MARROM_CLARO);
		dd.setForeground(Cores.MARROM_CLARO);
		dd.setPreferredSize(new Dimension(5, 5));
		pBordaClara.add(dd, BorderLayout.WEST);
		
		grid.add(pBordaEscura);
	}

	protected void labels() {
		int tamanhoFonteTitulo = 18;
		int tamanhoFonte = 14;
		Color corTexto = Cores.VINHO_ESCURO;
		
		//titulos
		JLabel lblTituloGerenciador = new JLabel("Gerenciador de Jogadores");
		lblTituloGerenciador.setFont(new Font("Henny Penny", Font.BOLD, tamanhoFonteTitulo));
		lblTituloGerenciador.setHorizontalAlignment(JLabel.CENTER);
		lblTituloGerenciador.setForeground(corTexto);
		pGerenciador.add(lblTituloGerenciador, BorderLayout.NORTH);
		
		JLabel lblTituloRank = new JLabel("Ranking");
		lblTituloRank.setFont(new Font("Henny Penny", Font.BOLD, tamanhoFonteTitulo));
		lblTituloRank.setHorizontalAlignment(JLabel.CENTER);
		lblTituloRank.setForeground(corTexto);
		pRank.add(lblTituloRank, BorderLayout.NORTH);

		JLabel lblTituloHistorico = new JLabel("Histórico de Partidas");
		lblTituloHistorico.setFont(new Font("Henny Penny", Font.BOLD, tamanhoFonteTitulo));
		lblTituloHistorico.setHorizontalAlignment(JLabel.CENTER);
		lblTituloHistorico.setForeground(corTexto);
		pHistorico.add(lblTituloHistorico, BorderLayout.NORTH);

		JLabel lblTituloAvisos = new JLabel("Avisos");
		lblTituloAvisos.setFont(new Font("Henny Penny", Font.BOLD, tamanhoFonteTitulo));
		lblTituloAvisos.setHorizontalAlignment(JLabel.CENTER);
		lblTituloAvisos.setForeground(corTexto);
		pAvisos.add(lblTituloAvisos, BorderLayout.NORTH);
		
		//sinopses
		Font fonteSinopse = new Font("Henny Penny", Font.PLAIN, tamanhoFonte);
		adicionarSinopse(pGerenciador, "Tabela com todos os Jogadores e editar dados deles.", fonteSinopse, corTexto);
		adicionarSinopse(pRank, "Ranking Solo e Multiplayer de todos os Jogadores.", fonteSinopse, corTexto);
		adicionarSinopse(pHistorico, "Histórico de partidas com pesquisa e filtro.", fonteSinopse, corTexto);
		adicionarSinopse(pAvisos, "Enviar aviso(s) para um (ou mais) jogador(es).", fonteSinopse, corTexto);
	}

	private void adicionarSinopse(JPanel painel, String texto, Font fonte, Color corTexto) {
		JLabel lbl = new JLabel("<html><div style='text-align: center;'>" + texto + "</div></html>");
		lbl.setFont(fonte);
		lbl.setHorizontalAlignment(JLabel.CENTER);
		lbl.setVerticalAlignment(JLabel.CENTER);
		lbl.setForeground(corTexto);
		lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 6, 12));
		painel.add(lbl, BorderLayout.CENTER);
	}
	
	protected void botoes() {
		int tamanhoFonte = 14;
		
		
		JButton botaoGerenciador = new JButton("Gerenciar Jogadores");
		botaoGerenciador.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		botaoGerenciador.setBackground(Cores.DOURADO_BANNER);
		botaoGerenciador.setForeground(Cores.MARROM_ESCURO);
		botaoGerenciador.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new TelaGerenciadorJogadoresAdmin().setVisible(true);
			}
		});
		southPanelBotao(pGerenciador, botaoGerenciador);
		
		JButton botaoRank = new JButton("Ranking");
		botaoRank.setFont(new Font("Henny Penny", Font.PLAIN, 12));
		botaoRank.setBackground(Cores.DOURADO_BANNER);
		botaoRank.setForeground(Cores.MARROM_ESCURO);
		botaoRank.addActionListener(new ActionListener() {
		public void actionPerformed(ActionEvent e) {
			new TelaRank(true).setVisible(true);;
		}
		});
//		botaoRank
		southPanelBotao(pRank, botaoRank);
		
		JButton botaoHistorico = new JButton("Histórico de Partidas");
		botaoHistorico.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		botaoHistorico.setBackground(Cores.DOURADO_BANNER);
		botaoHistorico.setForeground(Cores.MARROM_ESCURO);
		botaoHistorico.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new TelaHistoricoPartidasAdmin().setVisible(true);
			}
		});
//		botaoHistorico
		southPanelBotao(pHistorico, botaoHistorico);
		
		
		JButton botaoAvisos = new JButton("Enviar Aviso");
		botaoAvisos.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		botaoAvisos.setBackground(Cores.DOURADO_BANNER);
		botaoAvisos.setForeground(Cores.MARROM_ESCURO);
		botaoAvisos.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new TelaAvisosAdmin().setVisible(true);
			}
		});
//		botaoAvisos
		southPanelBotao(pAvisos, botaoAvisos);

		if (usuario != null) {
			JButton botaoVoltar = new JButton("Voltar");
			botaoVoltar.setFont(new Font("Henny Penny", Font.PLAIN, 16));
			botaoVoltar.setForeground(Cores.MARROM_ESCURO);
			botaoVoltar.setBackground(Cores.DOURADO_BANNER);
			botaoVoltar.setFocusPainted(false);
			botaoVoltar.setCursor(new Cursor(Cursor.HAND_CURSOR));
			botaoVoltar.setBounds(20, 20, 96, 36);
			botaoVoltar.addActionListener(e -> {
				dispose();
				new TelaPrincipalLogada(usuario);
			});
			add(botaoVoltar);
			setComponentZOrder(botaoVoltar, 0);
		}
		
	}

	private void southPanelBotao(JPanel painelBase, JButton botao) {
		JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER));
		p.setBackground(Cores.VERMELHO_CLARO);
		p.add(botao);
		painelBase.add(p, BorderLayout.SOUTH);
	}

	protected void titulo(int xTitulo, int yTitulo) {
		pAssistente = new JPanel(new FlowLayout(FlowLayout.CENTER));
		pAssistente.setBounds(0, yTitulo, wJanela, hTitulo + 12);
		pAssistente.setBackground(Cores.VERDE_ESCURO);
//		pAssistente.setBackground(Color.red);
		
		pTitulo = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
		pTitulo.setPreferredSize(new Dimension(wTitulo, hTitulo));
		pTitulo.setBackground(Cores.DOURADO_BANNER);
		pTitulo.setOpaque(true);
		
		Font fonte = new Font("Henny Penny", Font.BOLD, 46);
		
		JLabel black = new JLabel("Black");
		black.setFont(fonte);
		black.setVerticalAlignment(JLabel.CENTER);
		black.setForeground(Cores.MARROM_ESCURO);
		
		JLabel jack = new JLabel("Jack");
		jack.setFont(fonte);
		jack.setForeground(Cores.VERMELHO_ESCURO);
		pTitulo.add(black);
		pTitulo.add(jack);
		pAssistente.add(pTitulo);
		add(pAssistente);

	}

	protected void desenhar() {
		setSize(wJanela, hJanela);
		setResizable(false);
		setLayout(null);
		setLocationRelativeTo(null);
		if (usuario != null) {
			setDefaultCloseOperation(DISPOSE_ON_CLOSE);
			addWindowListener(new WindowAdapter() {
				@Override
				public void windowClosing(WindowEvent e) {
					new TelaPrincipalLogada(usuario);
				}
			});
		} else {
			setDefaultCloseOperation(EXIT_ON_CLOSE);
		}
		setTitle("Painel do Admin");
		URL url = getClass().getResource("/icone_vinteum_transparente.png");
		if (url != null) {
		    setIconImage(new ImageIcon(url).getImage());
		}
		getContentPane().setBackground(Cores.VERDE_ESCURO);
	}
}
