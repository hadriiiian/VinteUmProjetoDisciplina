package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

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

	
	public TelaPainelAdmin() {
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
		pGrid.setBackground(new Color(0x234332));
//		pGrid.setBackground(Color.GRAY);
		
		//mesinha 1
		pGerenciador = new JPanel(new BorderLayout());
		pGerenciador.setBackground(new Color(0xdd083d));
		
		bordaMesa(pGrid, pGerenciador);
		
		//mesinha 2
		pRank = new JPanel(new BorderLayout());
		pRank.setBackground(new Color(0xdd083d));
		bordaMesa(pGrid, pRank);
		
		//mesinha 3
		pAvisos = new JPanel(new BorderLayout());
		pAvisos.setBackground(new Color(0xdd083d));
		bordaMesa(pGrid, pAvisos);
		
		//mesinha 4
		pHistorico = new JPanel(new BorderLayout());
		pHistorico.setBackground(new Color(0xdd083d));
		bordaMesa(pGrid, pHistorico);
		
		add(pGrid);
	}

	private void bordaMesa(JPanel grid, JPanel painelDoBotao) {
		JPanel pBordaEscura = new JPanel(new BorderLayout());
		pBordaEscura.setBackground(new Color(0x4A231A));
		
		JPanel pBordaClara = new JPanel(new BorderLayout());
		pBordaClara.setBackground(new Color(0x703A2E));
		pBordaEscura.add(pBordaClara, BorderLayout.CENTER);
		
		JLabel a = new JLabel("a");
		a.setBackground(new Color(0x4A231A));
		a.setPreferredSize(new Dimension(5, 5));
		pBordaEscura.add(a, BorderLayout.NORTH);
		
		JLabel b = new JLabel("b");
		b.setBackground(new Color(0x4A231A));
		b.setPreferredSize(new Dimension(5, 5));
		pBordaEscura.add(b, BorderLayout.SOUTH);
		
		JLabel c = new JLabel("c");
		c.setBackground(new Color(0x4A231A));
		c.setPreferredSize(new Dimension(5, 5));
		pBordaEscura.add(c, BorderLayout.EAST);
		
		JLabel d = new JLabel("d");
		d.setBackground(new Color(0x4A231A));
		d.setPreferredSize(new Dimension(5, 5));
		pBordaEscura.add(d, BorderLayout.WEST);

		pBordaClara.add(painelDoBotao, BorderLayout.CENTER);
		
		JLabel aa = new JLabel("a");
		aa.setBackground(new Color(0x703A2E));
		aa.setPreferredSize(new Dimension(5, 5));
		pBordaClara.add(aa, BorderLayout.NORTH);
		
		JLabel bb = new JLabel("b");
		bb.setBackground(new Color(0x703A2E));
		bb.setPreferredSize(new Dimension(5, 5));
		pBordaClara.add(bb, BorderLayout.SOUTH);
		
		JLabel cc = new JLabel("c");
		cc.setBackground(new Color(0x703A2E));
		cc.setPreferredSize(new Dimension(5, 5));
		pBordaClara.add(cc, BorderLayout.EAST);
		
		JLabel dd = new JLabel("d");
		dd.setBackground(new Color(0x703A2E));
		dd.setPreferredSize(new Dimension(5, 5));
		pBordaClara.add(dd, BorderLayout.WEST);
		
		grid.add(pBordaEscura);
	}

	protected void labels() {
		int tamanhoFonteTitulo = 18;
		int tamanhoFonte = 14;
		Color corTexto = new Color(0x62041a);
		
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
		botaoGerenciador.setBackground(new Color(0xFFD54F));
		botaoGerenciador.setForeground(new Color(0x33220D));
		botaoGerenciador.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new TelaGerenciadorJogadoresAdmin().setVisible(true);
			}
		});
		southPanelBotao(pGerenciador, botaoGerenciador);
		
		JButton botaoRank = new JButton("Ranking");
		botaoRank.setFont(new Font("Henny Penny", Font.PLAIN, 12));
		botaoRank.setBackground(new Color(0xFFD54F));
		botaoRank.setForeground(new Color(0x33220D));
		botaoRank.addActionListener(new ActionListener() {
		public void actionPerformed(ActionEvent e) {
			new TelaRankAdmin().setVisible(true);;
		}
		});
//		botaoRank
		southPanelBotao(pRank, botaoRank);
		
		JButton botaoHistorico = new JButton("Histórico de Partidas");
		botaoHistorico.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		botaoHistorico.setBackground(new Color(0xFFD54F));
		botaoHistorico.setForeground(new Color(0x33220D));
		botaoHistorico.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(null, "WIP!", "Não implementado", JOptionPane.WARNING_MESSAGE);
			}
		});
//		botaoHistorico
		southPanelBotao(pHistorico, botaoHistorico);
		
		
		JButton botaoAvisos = new JButton("Enviar Aviso");
		botaoAvisos.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		botaoAvisos.setBackground(new Color(0xFFD54F));
		botaoAvisos.setForeground(new Color(0x33220D));
		botaoAvisos.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(null, "WIP!", "Não implementado", JOptionPane.WARNING_MESSAGE);
			}
		});
//		botaoAvisos
		southPanelBotao(pAvisos, botaoAvisos);
		
	}

	private void southPanelBotao(JPanel painelBase, JButton botao) {
		JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER));
		p.setBackground(new Color(0xdd083d));
		p.add(botao);
		painelBase.add(p, BorderLayout.SOUTH);
	}

	protected void titulo(int xTitulo, int yTitulo) {
		pAssistente = new JPanel(new FlowLayout(FlowLayout.CENTER));
		pAssistente.setBounds(0, yTitulo, wJanela, hTitulo + 12);
		pAssistente.setBackground(new Color(0x234332));
//		pAssistente.setBackground(Color.red);
		
		pTitulo = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
		pTitulo.setPreferredSize(new Dimension(wTitulo, hTitulo));
		pTitulo.setBackground(new Color(0xffc300));
		pTitulo.setOpaque(true);
		
		Font fonte = new Font("Henny Penny", Font.BOLD, 46);
		
		JLabel black = new JLabel("Black");
		black.setFont(fonte);
		black.setVerticalAlignment(JLabel.CENTER);
		black.setForeground(new Color(0x33220D));
		
		JLabel jack = new JLabel("Jack");
		jack.setFont(fonte);
		jack.setForeground(new Color(0xB5133A));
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
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setTitle("Painel do Admin");
		URL url = getClass().getResource("/icone_vinteum_transparente.png");
		if (url != null) {
		    setIconImage(new ImageIcon(url).getImage());
		}
		getContentPane().setBackground(new Color(0x234332));
	}

	public static void main(String[] args) {
		new TelaPainelAdmin() {};
	}
}
