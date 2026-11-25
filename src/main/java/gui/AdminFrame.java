package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.util.List;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javax.swing.*;
import javax.swing.JTable;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import logica.AdminController;
import modelo.Usuario;

public class AdminFrame extends JFrame{
	private static final long serialVersionUID = 1L;
	
	private AdminController controller;
	private JTable tabela;
	private JLabel lblStatus;
	private DefaultTableModel modeloTabela;
	private JPanel pTabela;
	
	public AdminFrame () {
		desenhar();
		this.controller = new AdminController();
		tabela();
		assistentes();
		coresJOptionPane();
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
	
	private void assistentes() {
		JLabel a = new JLabel("abc");
		a.setForeground(new Color(0x35644C));
		pTabela.add(a, BorderLayout.WEST);
		JLabel b = new JLabel("abc");
		b.setForeground(new Color(0x35644C));
		pTabela.add(b, BorderLayout.EAST);
		JLabel c = new JLabel("c");
		c.setForeground(new Color(0x35644C));
		pTabela.add(c, BorderLayout.SOUTH);
	}
	
	private void tabela() {
		pTabela = new JPanel();
		pTabela.setLayout(new BorderLayout());
		pTabela.setBackground(new Color(0x35644C));
		add(pTabela, BorderLayout.CENTER);
		
		String[] colunas = {"ID", "Nome", "E-mail", "Vitorias", "É Admin?", "Tá Ativo?"};
		
		modeloTabela = new DefaultTableModel(colunas, 0) {
			public boolean isCellEditable (int linha, int coluna) {
				return false;
			}
		};
		
		tabela = new JTable(modeloTabela);
		tabela.setBackground(new Color(0xF6174D)); // fundo das celulas
		tabela.setGridColor(new Color(0xF6174D)); // cor das linhas do grid
		tabela.setSelectionBackground(new Color(0xf83a66)); // cor da selecao
		tabela.setForeground(new Color(0x450717)); // cor da fonte
		tabela.getTableHeader().setBackground(new Color(0xdd083d)); //cor do cabeçalho
		tabela.getTableHeader().setForeground(new Color(0x450717)); // cor das letras do cabeçalho
		tabela.setFont(new Font("Henny Penny", Font.PLAIN, 12));
		tabela.getTableHeader().setFont(new Font("Henny Penny", Font.PLAIN, 14));
		
		// tirar linhas brancas do look and feel 
		TableCellRenderer base = tabela.getTableHeader().getDefaultRenderer();
		tabela.getTableHeader().setDefaultRenderer((table, value, isSelected, hasFocus, row, col) -> {
			JComponent c = (JComponent) base.getTableCellRendererComponent(
					table, value, isSelected, hasFocus, row, col);
			c.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x450717)));
			return c;
		});
		
		JScrollPane s = new JScrollPane(tabela);
		s.getViewport().setBackground(new Color(0xdd083d)); //cor do rolador
		s.setBackground(new Color(0xB5133A)); // cor do fundo do scroll pane em si
		s.setBorder(BorderFactory.createEmptyBorder()); // tira a borda branca do look and feel
		// seta a nova cor do canto do look and feel
		JPanel canto = new JPanel();
		canto.setBackground(new Color(0xF6174D));
		s.setCorner(JScrollPane.UPPER_RIGHT_CORNER, canto);
		
		pTabela.add(s, BorderLayout.CENTER);
		label();
		
		botoes();
		carregarTabela();
		
	}
	
	private void label() {
		lblStatus = new JLabel("Aguardando atualização...");
		lblStatus.setFont(new Font("Henny Penny", Font.PLAIN, 14));
		lblStatus.setHorizontalAlignment(SwingConstants.CENTER);
		pTabela.add(lblStatus, BorderLayout.NORTH);
	}
	
	private void botoes() {
		JPanel painelBotoes = new JPanel();
		painelBotoes.setBackground(new Color(0x703A2E));
		
		JButton btnAdmin = new JButton("Alternar Admin");
		btnAdmin.setFont(new Font("Henny Penny", Font.PLAIN, 12));
		btnAdmin.setBackground(new Color(0xFFD54F));
		btnAdmin.setForeground(new Color(0x33220D));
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
		painelBotoes.add(btnAdmin);
		
		JButton btnAtivo = new JButton("Ativar/Desativar");
		btnAtivo.setFont(new Font("Henny Penny", Font.PLAIN, 12));
		btnAtivo.setBackground(new Color(0xFFD54F));
		btnAtivo.setForeground(new Color(0x33220D));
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
		painelBotoes.add(btnAtivo);
		
		JButton btnAtualizar = new JButton("Atualizar");
		btnAtualizar.setFont(new Font("Henny Penny", Font.PLAIN, 12));
		btnAtualizar.setBackground(new Color(0xFFD54F));
		btnAtualizar.setForeground(new Color(0x33220D));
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
		painelBotoes.add(btnAtualizar);

		JButton btnRanking = new JButton("Ranking");
		btnRanking.setFont(new Font("Henny Penny", Font.PLAIN, 12));
		btnRanking.setBackground(new Color(0xFFD54F));
		btnRanking.setForeground(new Color(0x33220D));
		btnRanking.addActionListener(e -> {
			JOptionPane.showMessageDialog(this, controller.textoDoRanking(),
					"Ranking de Jogadores", JOptionPane.INFORMATION_MESSAGE);
		});
		
		painelBotoes.add(btnRanking);
		
		add(painelBotoes, BorderLayout.SOUTH);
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
	
	private void desenhar() {
		setTitle("Painel do Administrador");
		setSize(750, 400);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout());
	}
	
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			AdminFrame admin = new AdminFrame();
			admin.setVisible(true);
		});
	
}

}
