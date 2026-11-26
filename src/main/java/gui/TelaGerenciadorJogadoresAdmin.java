package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.NoSuchElementException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import logica.AdminController;
import modelo.Usuario;

public class TelaGerenciadorJogadoresAdmin extends TelaTabelaAdmin{
	private static final long serialVersionUID = 1L;
	
	private JTable tabela;
	private JLabel lblStatus;
	private DefaultTableModel modeloTabela;
	
	private JPanel pDadosModificados;
	private JPanel pBotoesDados;
	private JTextField txtId;
	private JTextField txtNome;
	private JTextField txtEmail;
	private JTextField txtNovaSenha;
	private JLabel lblSituacaoValor;
	
	public TelaGerenciadorJogadoresAdmin () {
		super(new AdminController(), true, true, true);
		dados();
	}
	
	private void dados() {
		JPanel pEsquerda = new JPanel(new BorderLayout());
		pEsquerda.add(pTabela, BorderLayout.CENTER);
		pEsquerda.add(getPainelBotoes(), BorderLayout.SOUTH);
		add(pEsquerda, BorderLayout.CENTER);

		pDadosModificados = new JPanel(new BorderLayout());
		pDadosModificados.setOpaque(true);
		pDadosModificados.setBackground(new Color(0x703A2E));
		pDadosModificados.setPreferredSize(new Dimension(250, 0));

		JPanel pFormulario = new JPanel(new GridBagLayout());
		pFormulario.setOpaque(false);
		pFormulario.setBorder(BorderFactory.createEmptyBorder(14, 14, 10, 14));

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(6, 4, 6, 4);
		gbc.anchor = GridBagConstraints.WEST;
		gbc.fill = GridBagConstraints.HORIZONTAL;

		JLabel lblTituloForm = new JLabel("Edição do Perfil", SwingConstants.CENTER);
		lblTituloForm.setFont(new Font("Henny Penny", Font.PLAIN, 16));
		lblTituloForm.setForeground(new Color(0xFFD54F));
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.gridwidth = 2;
		gbc.weightx = 1.0;
		pFormulario.add(lblTituloForm, gbc);
		gbc.gridwidth = 1;

		txtId = criarCampo(false);
		txtId.setBackground(new Color(0xD7CCC8));
		txtNome = criarCampo(true);
		txtEmail = criarCampo(true);
		txtNovaSenha = criarCampo(true);

		lblSituacaoValor = new JLabel("-");
		lblSituacaoValor.setFont(new Font("Henny Penny", Font.PLAIN, 13));
		lblSituacaoValor.setForeground(new Color(0xFFD54F));

		adicionarLinhaFormulario(pFormulario, gbc, 1, "ID:", txtId);
		adicionarLinhaFormulario(pFormulario, gbc, 2, "Nome:", txtNome);
		adicionarLinhaFormulario(pFormulario, gbc, 3, "E-mail:", txtEmail);
		adicionarLinhaFormulario(pFormulario, gbc, 4, "Nova Senha:", txtNovaSenha);
		adicionarLinhaFormulario(pFormulario, gbc, 5, "Situação:", lblSituacaoValor);

		// empurra os campos pro topo do painel marrom claro
		gbc.gridx = 0;
		gbc.gridy = 6;
		gbc.gridwidth = 2;
		gbc.weighty = 1.0;
		gbc.fill = GridBagConstraints.BOTH;
		JPanel espacador = new JPanel();
		espacador.setOpaque(false);
		pFormulario.add(espacador, gbc);

		pBotoesDados = new JPanel(new FlowLayout(FlowLayout.CENTER));
		pBotoesDados.setOpaque(true);
		pBotoesDados.setBackground(new Color(0x4A231A));

		JButton btnSalvar = new JButton("Salvar Alterações");
		btnSalvar.setFont(new Font("Henny Penny", Font.PLAIN, 14));
		btnSalvar.setBackground(new Color(0xFFD54F));
		btnSalvar.setForeground(new Color(0x33220D));
		btnSalvar.addActionListener(e -> {
			
		});
		pBotoesDados.add(btnSalvar);

		pDadosModificados.add(pFormulario, BorderLayout.CENTER);
		pDadosModificados.add(pBotoesDados, BorderLayout.SOUTH);
		add(pDadosModificados, BorderLayout.EAST);
	}

	private JTextField criarCampo(boolean editavel) {
		JTextField campo = new JTextField();
		campo.setFont(new Font("SansSerif", Font.PLAIN, 12));
		campo.setEditable(editavel);
		campo.setPreferredSize(new Dimension(120, 24));
		return campo;
	}

	private void adicionarLinhaFormulario(JPanel painel, GridBagConstraints gbc, int linha, String rotulo, JComponent campo) {
		JLabel lbl = new JLabel(rotulo);
		lbl.setFont(new Font("Henny Penny", Font.PLAIN, 13));
		lbl.setForeground(new Color(0xFFD54F));

		gbc.gridy = linha;
		gbc.gridx = 0;
		gbc.weightx = 0.0;
		gbc.weighty = 0.0;
		gbc.fill = GridBagConstraints.NONE;
		painel.add(lbl, gbc);

		gbc.gridx = 1;
		gbc.weightx = 1.0;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		painel.add(campo, gbc);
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
		pTabela = new JPanel();
		pTabela.setLayout(new BorderLayout());
		pTabela.setBackground(new Color(0x35644C));
		add(pTabela, BorderLayout.CENTER);
		
		String[] colunas = {"ID", "Nome", "E-mail", "É Admin?", "Tá Ativo?"};
		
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
		coresJOptionPane();
		carregarTabela();
		
	}
	
	private void label() {
		lblStatus = new JLabel("Aguardando atualização...");
		lblStatus.setFont(new Font("Henny Penny", Font.PLAIN, 14));
		lblStatus.setForeground(new Color(0x122119));
		lblStatus.setHorizontalAlignment(SwingConstants.CENTER);
		pTabela.add(lblStatus, BorderLayout.NORTH);
	}
	
	protected void botoes() {
		int tamanhoFonte = 14;
		
		JButton btnAviso = new JButton("Aviso");
		btnAviso.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		btnAviso.setBackground(new Color(0xFFD54F));
		btnAviso.setForeground(new Color(0x33220D));
		btnAviso.addActionListener(e -> {
			String titulo = JOptionPane.showInputDialog(
					this,
					"Titulo do aviso:",
					"Enviar Aviso",
					JOptionPane.PLAIN_MESSAGE
					);
			
			if (titulo == null) {
				return;
			}
			
			String mensagem = JOptionPane.showInputDialog(
					this,
					"Mensagem do aviso:",
					"Enviar Aviso",
					JOptionPane.PLAIN_MESSAGE
			);
			
			if (mensagem == null) {
				return;
			}
			
			int linha = tabela.getSelectedRow();
			Integer idDestino = null;
			
			if (linha != -1) {
				int idSelecionado = (int) modeloTabela.getValueAt(linha,  0);
				String nomeSelecionado = String.valueOf(modeloTabela.getValueAt(linha,  1));
				int escolha = JOptionPane.showConfirmDialog(
						this,
						"Enviar apenas para " + nomeSelecionado + " (ID " + idSelecionado 
						+ ")?\n" + "Escolha 'Não' para enviar para todos os jogadores.",
						"Destinatario do Aviso",
						JOptionPane.YES_NO_CANCEL_OPTION
						);
				
				if (escolha == JOptionPane.CANCEL_OPTION || escolha == JOptionPane.CLOSED_OPTION) {
					return;
				}
				
				if (escolha == JOptionPane.YES_OPTION) {
					idDestino = idSelecionado;
				}
				
			}
			
			try {
				boolean salvou = getController().enviarAviso(titulo, mensagem, idDestino);
				if (salvou) {
					JOptionPane.showMessageDialog(
							this,
							"Aviso enviado e salvo!",
							"Sucesso",
							JOptionPane.INFORMATION_MESSAGE
							);
				} else {
					JOptionPane.showMessageDialog(
					this,
					"Não foi possível salvar o aviso",
					"Erro",
					JOptionPane.ERROR_MESSAGE
					);
				}
			} catch (IllegalArgumentException | NoSuchElementException ex) {
				JOptionPane.showMessageDialog(
						this,
						ex.getMessage(),
						"Atenção",
						JOptionPane.WARNING_MESSAGE
						);
			}
			
		});
		getPainelBotoes().add(btnAviso);
		
		JButton btnAdmin = new JButton("Promover Admin");
		btnAdmin.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		btnAdmin.setBackground(new Color(0xFFD54F));
		btnAdmin.setForeground(new Color(0x33220D));
		btnAdmin.addActionListener(e -> {
			int linha = tabela.getSelectedRow();
			if (linha == -1) {
				JOptionPane.showMessageDialog(this, "Selecione um usuario da tabela.");
				return;
			}
			int id = (int) modeloTabela.getValueAt(linha, 0);
			boolean adminAtual = "Sim".equals(modeloTabela.getValueAt(linha, 3));
			try {
				boolean ok = getController().alterarStatusAdmin(id, !adminAtual);
				if (!ok) {
					JOptionPane.showMessageDialog(this,  "Não foi possivel salvar a alteração");
				}
				carregarTabela();
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
			}
		});
		getPainelBotoes().add(btnAdmin);
		
		JButton btnAtivo = new JButton("Ativar/Desativar");
		btnAtivo.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		btnAtivo.setBackground(new Color(0xFFD54F));
		btnAtivo.setForeground(new Color(0x33220D));
		btnAtivo.addActionListener(e -> {
			int linha = tabela.getSelectedRow();
				
				if (linha == -1) {
					JOptionPane.showMessageDialog(this, "Selecione um usuario da tabela.");
					return;
				}
				
				int id = (int) modeloTabela.getValueAt(linha, 0);
				boolean statusAtual = "Ativo".equals(modeloTabela.getValueAt(linha, 4));
				
			try {
				
				boolean ok = getController().alterarStatusAtivo(id, !statusAtual);
				if(!ok) {
					JOptionPane.showMessageDialog(this, "Não foi possível salvar a alteração.");
				}
				carregarTabela();
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
			}
		
		});
		getPainelBotoes().add(btnAtivo);
		
		JButton btnAtualizar = new JButton("Atualizar");
		btnAtualizar.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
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
		getPainelBotoes().add(btnAtualizar);
	}

	private void carregarTabela() {
		modeloTabela.setRowCount(0);
		
		try {
			List<Usuario> usuarios = getController().listarUsuarios();

			for (Usuario usuario : usuarios) {
				String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
				lblStatus.setText("Atualizado às " + hora + " - " + usuarios.size() + " usuário(s)");
				Object[] linha = {
					usuario.getId(),
					usuario.getNome(),
					usuario.getEmail() != null ? usuario.getEmail() : "Sem E-mail",
					usuario.isAdmin() ? "Sim" : "Não",
					usuario.isAtivo() ? "Ativo" : "Inativo"
				};
				modeloTabela.addRow(linha);
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Erro ao carregar usuários: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}
	
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			TelaGerenciadorJogadoresAdmin admin = new TelaGerenciadorJogadoresAdmin();
			admin.setVisible(true);
		});
	
}

}
