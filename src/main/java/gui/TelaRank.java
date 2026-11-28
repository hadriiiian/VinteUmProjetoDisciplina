package gui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.Rectangle;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javax.swing.*;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableModel;

import logica.AdminController;

public class TelaRank extends TelaTabelaAdmin{
	private static final long serialVersionUID = 1L;
	
	
	private JPanel pTabelaMultiplayer;
	private JScrollPane scrollPaneMultiplayer;
	private DefaultTableModel modeloTabelaMultiplayer;
	
	private JPanel pTabelaSolo;
	private JScrollPane scrollPaneSolo;
	private DefaultTableModel modeloTabelaSolo;
	
	private JLabel lblStatus;
	
	public TelaRank (boolean admin) {
		super(1000, 450, new AdminController(), true, true, false, false, admin ? Cores.VERDE_ESCURO : Cores.VERDE);
		if (admin)
			setTitle("Painel Admnistrativo - Ranking");
		else
			setTitle("Ranking");
	}
	
	private void coresJOptionPane() {
		// fundo do joptionpane 
		UIManager.put("OptionPane.background", Cores.VERMELHO_TABELA);
		UIManager.put("Panel.background", Cores.VERMELHO_TABELA);

		//cor da mensagem
		UIManager.put("OptionPane.messageForeground", Cores.VINHO_ESCURO);

		// cor do botao
		UIManager.put("Button.background", Cores.DOURADO);
		UIManager.put("Button.foreground", Cores.MARROM_ESCURO);
		UIManager.put("Button.focus", Cores.TRANSPARENTE);
	}
	
	protected void tabela() {
		pTabela = new JPanel(new BorderLayout());
		pTabela.setBackground(corFundo);
	    add(pTabela, BorderLayout.CENTER);
	    
	    label();

	    JTabbedPane abas = new JTabbedPane();
	    abas.setBackground(Cores.VERMELHO_CLARO);
	    abas.setFont(new Font("Henny Penny", Font.PLAIN, 12));
	    abas.addTab("Rank Solo", tabelaSolo());
	    abas.addTab("Rank Multiplayer", tabelaMultiplayer());
	    //pintar as abas pra nao ficar feio
	    abas.setUI(new BasicTabbedPaneUI() {
	        protected void installDefaults() {
	            super.installDefaults();
	            contentBorderInsets = new Insets(2, 2, 2, 2);
	        }
	        
	        protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
	            g.setColor(Cores.VERMELHO_BORDA_ABA);
	            int y = calculateTabAreaHeight(tabPlacement, runCount, maxTabHeight);
	            g.drawRect(0, y, tabPane.getWidth() - 1, tabPane.getHeight() - y - 1);
	        }
	        
	        protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
	            g.setColor(isSelected ? Cores.VERMELHO_SELECAO : Cores.VERMELHO_CLARO);
	            g.fillRect(x, y, w, h);
	        }
	        
	        protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
	            g.setColor(Cores.VERMELHO_BORDA_ABA);
	            g.drawRect(x, y, w - 1, h - 1);
	        }
	        
	        protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects, int tabIndex, Rectangle iconRect, Rectangle textRect, boolean isSelected) {}
	    });
	    pTabela.add(abas, BorderLayout.CENTER);
	    
	    botoes();
	    coresJOptionPane();
	}
	
 	protected JPanel tabelaSolo() {
		Object[] c = getController().tabelaRankingSolo();
		modeloTabelaSolo = (DefaultTableModel) c[0];
		scrollPaneSolo = (JScrollPane) c[2];

		pTabelaSolo = new JPanel();
		pTabelaSolo.setLayout(new BorderLayout());
		pTabelaSolo.setBackground(corFundo);
		
		pTabelaSolo.add(scrollPaneSolo, BorderLayout.CENTER);
		carregarTabelaSolo();
		return pTabelaSolo;
	}
	
	private void carregarTabelaSolo() {
		getController().carregarTabelaSolo();
		String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
		lblStatus.setText("Atualizado às " + hora + " - " + modeloTabelaSolo.getRowCount() + " usuário(s)");
	}
	
	protected JPanel tabelaMultiplayer() {
		Object[] c = getController().tabelaRankingMultiplayer();
		modeloTabelaMultiplayer = (DefaultTableModel) c[0];
		scrollPaneMultiplayer = (JScrollPane) c[2];

		pTabelaMultiplayer = new JPanel();
		pTabelaMultiplayer.setLayout(new BorderLayout());
		pTabelaMultiplayer.setBackground(corFundo);
		
		pTabelaMultiplayer.add(scrollPaneMultiplayer, BorderLayout.CENTER);
		carregarTabelaMultiplayer();
		
		return pTabelaMultiplayer;
	}
	
	private void carregarTabelaMultiplayer() {
		getController().carregarTabelaMultiplayer();
		String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
		lblStatus.setText("Atualizado às " + hora + " - " + modeloTabelaMultiplayer.getRowCount() + " usuário(s)");
	}

	private void label() {
		lblStatus = new JLabel("Aguardando atualização...");
		lblStatus.setFont(new Font("Henny Penny", Font.PLAIN, 14));
		lblStatus.setForeground(corFundo.equals(Cores.VERDE_ESCURO) ? Cores.VERDE_CLARO : Cores.VERDE_TEXTO_STATUS);
		lblStatus.setHorizontalAlignment(SwingConstants.CENTER);
		pTabela.add(lblStatus, BorderLayout.SOUTH);
	}
	
	protected void botoes() {
		int tamanhoFonte = 14;
		
		JButton btnAtualizar = new JButton("Atualizar");
		btnAtualizar.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		btnAtualizar.setBackground(Cores.DOURADO);
		btnAtualizar.setForeground(Cores.MARROM_ESCURO);
		btnAtualizar.addActionListener(e -> {
			carregarTabelaSolo();
			carregarTabelaMultiplayer();
			btnAtualizar.setText("Atualizado!");
			btnAtualizar.setEnabled(false);
			Timer timer = new Timer(800, ev -> {
				btnAtualizar.setText("Atualizar");
				btnAtualizar.setEnabled(true);
			});
			timer.setRepeats(false);
			timer.start();
		});
		getPainelBotoes().add(btnAtualizar);
	}
	
	public static void main(String[] args) {
		new TelaRank(true).setVisible(true);;
	}
}
