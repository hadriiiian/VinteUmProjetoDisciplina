package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.event.ActionListener;
import java.util.List;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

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
	private JLabel lblStatus;
	private DefaultTableModel modeloTabela;
	
	public AdminFrame () {
		
		this.controller = new AdminController();
		
		setTitle("Painel do Administrador");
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
	lblStatus = new JLabel("Aguardando atualização...");
	lblStatus.setHorizontalAlignment(SwingConstants.CENTER);
	add(lblStatus, BorderLayout.NORTH);
	
	
	JPanel painelBotoes = new JPanel();
	JButton btnAdmin = new JButton("Alternar Admin");
	JButton btnAtivo = new JButton("Ativar/Desativar");
	JButton btnAtualizar = new JButton("Atualizar");
	JButton btnRanking = new JButton("Ranking");
	painelBotoes.add(btnRanking);
	painelBotoes.setBackground(new Color(0x703A2E));
	painelBotoes.add(btnAdmin);
	painelBotoes.add(btnAtivo);
	painelBotoes.add(btnAtualizar);
	
	add(painelBotoes, BorderLayout.SOUTH);
	
	btnAtualizar.addActionListener(e -> {
	    carregarTabela();
	    btnAtualizar.setText("Atualizado!");
	    btnAtualizar.setEnabled(false);
	    Timer timer = new Timer(800, ev -> {
	        btnAtualizar.setText("Atualizar");
	        btnAtualizar.setEnabled(true);
	    });
	    timer.setRepeats(false);
	    timer.start();
	});
	
	btnRanking.addActionListener(e -> {
	    JOptionPane.showMessageDialog(this, controller.textoDoRanking(),
	            "Ranking de Jogadores", JOptionPane.INFORMATION_MESSAGE);
	});
	
	btnAdmin.addActionListener(e -> {
		int linha = tabela.getSelectedRow();
		if (linha == -1) {
			JOptionPane.showMessageDialog(this, "Selecione um usuario da tabela.");
			return;
		}
			int id = (int) modeloTabela.getValueAt(linha, 0);
			boolean adminAtual = (boolean) modeloTabela.getValueAt(linha, 4);
		try {
			
			boolean ok = controller.alterarStatusAdmin(id, !adminAtual);
			if (!ok) {
				JOptionPane.showMessageDialog(this,  "Não foi possivel salvar a alteração");
			}
			carregarTabela();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Selecione um usuario da tabela.");
		}
	});

	btnAtivo.addActionListener(e -> {
		int linha = tabela.getSelectedRow();
			
			if (linha == -1) {
				JOptionPane.showMessageDialog(this, "Selecione um usuario da tabela.");
				return;
			}
			
			int id = (int) modeloTabela.getValueAt(linha, 0);
			boolean statusAtual = (boolean) modeloTabela.getValueAt(linha, 5);
			
		try {
			
			boolean ok = controller.alterarStatusAtivo(id, !statusAtual);
			if(!ok) {
				JOptionPane.showMessageDialog(this, "Não foi possível salvar a alteração.");
			}
			carregarTabela();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
});

	carregarTabela();
	
	}
	private void carregarTabela() {
		modeloTabela.setRowCount(0);
		
		try {
			List<Usuario> usuarios = controller.listarUsuarios();

			for (Usuario usuario : usuarios) {
				String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
				lblStatus.setText("Atualizado às " + hora + " - " + usuarios.size() + " usuário(s)");
				Object[] linha = {
					usuario.getId(),
					usuario.getNome(),
					usuario.getEmail() != null ? usuario.getEmail() : "Sem E-mail",
					usuario.getVitorias(),
					usuario.isAdmin(),
					usuario.isAtivo()
				};
				modeloTabela.addRow(linha);
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Erro ao carregar usuários: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}
	
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			AdminFrame admin = new AdminFrame();
			admin.setVisible(true);
		});
	
}

}
