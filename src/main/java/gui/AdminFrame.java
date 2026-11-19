package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.*;
import javax.swing.JTable;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.table.DefaultTableModel;

import logica.AdminController;
import modelo.Usuario;

public class AdminFrame extends JFrame{
	
	private AdminController controller;
	private JTable tabela;
	private DefaultTableModel modeloTabela;
	
	public AdminFrame () {
		
		this.controller = new AdminController();
		
		setTitle("Painel do Admnistrador");
		setBackground(new Color(162, 206, 184));
		setSize(750, 400);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout());
		
		
		String[] colunas = {"ID", "Nome", "E-mail", "Vitorias", "Admin?", "Ativo?"};
		
		modeloTabela = new DefaultTableModel(colunas, 0) {
		
		public boolean isCellEditable (int linha, int coluna) {
			return false;
		}
	};
	
	tabela = new JTable(modeloTabela);
	add(new JScrollPane(tabela), BorderLayout.CENTER);
	
	
	JPanel painelBotoes = new JPanel();
	JButton btnAdmin = new JButton("Alternar Admin");
	JButton btnAtivo = new JButton("Ativar/Desativar");
	JButton btnAtualizar = new JButton("Atualizar");
	painelBotoes.setBackground(new Color(0x703A2E));
	painelBotoes.add(btnAdmin);
	painelBotoes.add(btnAtivo);
	painelBotoes.add(btnAtualizar);
	
	add(painelBotoes, BorderLayout.SOUTH);
	
	btnAtualizar.addActionListener(e -> carregarTabela());

	
	btnAdmin.addActionListener(e -> {
		int linha = tabela.getSelectedRow();
		if(linha != -1) {
			int id = (int) modeloTabela.getValueAt(linha, 0);
			boolean adminAtual = (boolean) modeloTabela.getValueAt(linha, 4);
			
			controller.alterarStatusAdmin(id, !adminAtual);
			carregarTabela();
		} else {
			JOptionPane.showMessageDialog(this, "Selecione um usuario da tabela.");
		}
	});

	btnAtivo.addActionListener(e -> {
		int linha = tabela.getSelectedRow();
		if(linha != -1) {
			int id = (int) modeloTabela.getValueAt(linha, 0);
			boolean statusAtual = (boolean) modeloTabela.getValueAt(linha, 5);
			
			controller.alterarStatusAtivo(id, !statusAtual);
			carregarTabela();
			} else {
				JOptionPane.showMessageDialog(this, "Selecione um usuario.");
			}
});

	carregarTabela();
	
	}
	private void carregarTabela() {
		modeloTabela.setRowCount(0);
		
		List<Usuario> usuarios = controller.listarUsuarios();
		
		for (Usuario usuario : usuarios) {
			Object[] linha = {
				usuario.getId(),
				usuario.getNome(),
				usuario.getEmail() != null ? usuario.getEmail()															 : "Sem E-mail",
				usuario.getVitorias(),
				usuario.isAdmin(),
				usuario.isAtivo()
			};
			modeloTabela.addRow(linha);
	
		}
	}
	
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			AdminFrame admin = new AdminFrame();
			admin.setVisible(true);
		});
	
}

}
