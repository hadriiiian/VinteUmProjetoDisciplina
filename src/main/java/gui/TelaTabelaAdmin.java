package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import logica.AdminController;

public abstract class TelaTabelaAdmin extends JFrame {
	private static final long serialVersionUID = 1L;
	
	private JPanel painelBotoes;
	protected JPanel pTabela;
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
	public TelaTabelaAdmin(AdminController controller, boolean bExiste, boolean cExiste, boolean cEmbaixo) {
		desenhar();
		this.controller = controller;
		rodape();
		tabela();
		assistentes(bExiste, cExiste, cEmbaixo);
	}
	
	public TelaTabelaAdmin() {
		this(new AdminController(), true, true, true);
	}

	protected abstract void tabela();

	private void desenhar() {
		setTitle("Painel do Administrador");
		setSize(750, 400);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout());
	}
	
	private void rodape() {
		painelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
		painelBotoes.setBackground(new Color(0x703A2E));
		add(painelBotoes, BorderLayout.SOUTH);
	}
	
	private void assistentes(boolean bExiste, boolean cExiste, boolean cEmbaixo) {
		JLabel a = new JLabel("abc");
		a.setForeground(new Color(0x35644C));
		pTabela.add(a, BorderLayout.WEST);
		
		if (bExiste) {
			JLabel b = new JLabel("abc");
			b.setForeground(new Color(0x35644C));
			pTabela.add(b, BorderLayout.EAST);
		}
		
		if (cExiste) {
			JLabel c = new JLabel("c");
			c.setForeground(new Color(0x35644C));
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
