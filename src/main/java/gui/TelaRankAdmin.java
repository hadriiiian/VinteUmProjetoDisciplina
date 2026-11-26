package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import logica.AdminController;

public class TelaRankAdmin extends TelaTabelaAdmin{
	private static final long serialVersionUID = 1L;
	
	private JScrollPane s;
	private JLabel lblStatus;
	private DefaultTableModel modeloTabela;
	
	public TelaRankAdmin () {
		super(new AdminController(), false, false, true);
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
	
	protected void tabela() {tabelaSolo();}
	
	protected void tabelaSolo() {
		Object[] c = getController().tabelaRankingSolo();
		modeloTabela = (DefaultTableModel) c[0];
		s = (JScrollPane) c[2];

		pTabela = new JPanel();
		pTabela.setLayout(new BorderLayout());
		pTabela.setBackground(new Color(0x35644C));
		add(pTabela, BorderLayout.CENTER);
		
		pTabela.add(s, BorderLayout.CENTER);
		label();
		botoes();
		coresJOptionPane();
		carregarTabelaSolo();
	}
	
	private void carregarTabelaSolo() {
		getController().carregarTabelaSolo();
		String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
		lblStatus.setText("Atualizado às " + hora + " - " + modeloTabela.getRowCount() + " usuário(s)");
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
