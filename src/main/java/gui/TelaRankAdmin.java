package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.Rectangle;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableModel;

import logica.AdminController;

public class TelaRankAdmin extends TelaTabelaAdmin{
	private static final long serialVersionUID = 1L;
	
	
	private JPanel pTabelaMultiplayer;
	private JScrollPane scrollPaneMultiplayer;
	private DefaultTableModel modeloTabelaMultiplayer;
	
	private JPanel pTabelaSolo;
	private JScrollPane scrollPaneSolo;
	private DefaultTableModel modeloTabelaSolo;
	
	private JLabel lblStatus;
	
	public TelaRankAdmin () {
		super(1000, 450, new AdminController(), true, true, false, false);
	}
	
	private void coresJOptionPane() {
		// fundo do joptionpane 
		UIManager.put("OptionPane.background", new Color(0xF6174D));
		UIManager.put("Panel.background", new Color(0xF6174D));

		//cor da mensagem
		UIManager.put("OptionPane.messageForeground", new Color(0x450717));

		// cor do botao
		UIManager.put("Button.background", new Color(0xFFD54F));
		UIManager.put("Button.foreground", new Color(0x33220D));
		UIManager.put("Button.focus", new Color(0, 0, 0, 0));
	}
	
	protected void tabela() {
		Color borda = new Color(0x8b0e2d);
		Color abaSel = new Color(0xf83a66);
		
		pTabela = new JPanel(new BorderLayout());
	    pTabela.setBackground(new Color(0x35644C));
	    add(pTabela, BorderLayout.CENTER);
	    
	    label();

	    JTabbedPane abas = new JTabbedPane();
	    abas.setBackground(new Color(0xdd083d));
	    abas.setFont(new Font("Henny Penny", Font.PLAIN, 12));
	    abas.addTab("Rank Solo", tabelaSolo());
	    abas.addTab("Rank Multiplayer", tabelaMultiplayer());
	    abas.setUI(new BasicTabbedPaneUI() {
	        @Override
	        protected void installDefaults() {
	            super.installDefaults();
	            contentBorderInsets = new Insets(2, 2, 2, 2);
	        }
	        @Override
	        protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
	            g.setColor(borda);
	            int y = calculateTabAreaHeight(tabPlacement, runCount, maxTabHeight);
	            g.drawRect(0, y, tabPane.getWidth() - 1, tabPane.getHeight() - y - 1);
	        }
	        @Override
	        protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
	            g.setColor(isSelected ? abaSel : new Color(0xdd083d));
	            g.fillRect(x, y, w, h);
	        }
	        @Override
	        protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
	            g.setColor(borda);
	            g.drawRect(x, y, w - 1, h - 1);
	        }
	        @Override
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
		pTabelaSolo.setBackground(new Color(0x35644C));
		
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
		pTabelaMultiplayer.setBackground(new Color(0x35644C));
		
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
		lblStatus.setForeground(new Color(0x122119));
		lblStatus.setHorizontalAlignment(SwingConstants.CENTER);
		pTabela.add(lblStatus, BorderLayout.SOUTH);
	}
	
	protected void botoes() {
		int tamanhoFonte = 14;
		
		JButton btnAtualizar = new JButton("Atualizar");
		btnAtualizar.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		btnAtualizar.setBackground(new Color(0xFFD54F));
		btnAtualizar.setForeground(new Color(0x33220D));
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
		SwingUtilities.invokeLater(() -> {
			TelaRankAdmin admin = new TelaRankAdmin();
			admin.setVisible(true);
		});
	
}

}
