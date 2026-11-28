package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.net.URL;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import logica.AdminController;

public abstract class TelaTabelaAdmin extends JFrame {
	private static final long serialVersionUID = 1L;
	
	private JPanel painelBotoes;
	protected JPanel pTabela;
	protected final Color corFundo;
	private AdminController controller;
	
	//getters
	public JPanel getpTabela() {
		return pTabela;
	}

	public JPanel getPainelBotoes() {
		return painelBotoes;
	}
	
	public AdminController getController() {
		return controller;
	}
	
	//setters
	public void setpTabela(JPanel pTabela) {
		this.pTabela = pTabela;
	}
	
	public void setController(AdminController controller) {
		this.controller = controller;
	}

	//construtor
	public TelaTabelaAdmin(int wJanela, int hJanela, AdminController controller, boolean bExiste, boolean cExiste, boolean cEmbaixo, boolean botoesRodapeEsquerda) {
		this(wJanela, hJanela, controller, bExiste, cExiste, cEmbaixo, botoesRodapeEsquerda, Cores.VERDE_ESCURO);
	}

	public TelaTabelaAdmin(int wJanela, int hJanela, AdminController controller, boolean bExiste, boolean cExiste, boolean cEmbaixo, boolean botoesRodapeEsquerda, Color corFundo) {
		this.corFundo = corFundo != null ? corFundo : Cores.VERDE_ESCURO;
		desenhar(wJanela, hJanela);
		this.controller = controller;
		rodape(botoesRodapeEsquerda);
		tabela();
		assistentes(bExiste, cExiste, cEmbaixo);
	}
	
	public TelaTabelaAdmin() {
		this(750, 400, new AdminController(), true, true, true, false);
	}

	protected abstract void tabela();

	private void desenhar(int wJanela, int hJanela) {
		setResizable(false);
		setSize(wJanela, hJanela);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
		URL url = getClass().getResource("/icone_vinteum_transparente.png");
		if (url != null) {
		    setIconImage(new ImageIcon(url).getImage());
		}
		setLayout(new BorderLayout());
	}
	
	private void rodape(boolean botoesRodapeEsquerda) {
		if (botoesRodapeEsquerda)
			painelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
		else 
			painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER));
		painelBotoes.setBackground(Cores.MARROM_CLARO);
		add(painelBotoes, BorderLayout.SOUTH);
	}
	
	private void assistentes(boolean bExiste, boolean cExiste, boolean cEmbaixo) {
		JLabel a = new JLabel("abc");
		a.setForeground(corFundo);
		pTabela.add(a, BorderLayout.WEST);
		
		if (bExiste) {
			JLabel b = new JLabel("abc");
			b.setForeground(corFundo);
			pTabela.add(b, BorderLayout.EAST);
		}
		
		if (cExiste) {
			JLabel c = new JLabel("c");
			c.setForeground(corFundo);
			if (cEmbaixo)
				pTabela.add(c, BorderLayout.SOUTH);
			else
				pTabela.add(c, BorderLayout.NORTH);
		} else {
			cEmbaixo = false;
		}
	}
	
	protected abstract void botoes();
	
	
}
