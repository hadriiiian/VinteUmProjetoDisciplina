package gui;

import java.awt.BorderLayout;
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

public class TelaGerenciadorJogadoresAdmin extends TelaTabela{
	private static final long serialVersionUID = 1L;
	
	private JTable tabela;
	private JLabel lblStatus;
	private DefaultTableModel modeloTabela;
	
	private JPanel pDadosModificados;
	private JPanel pBotoesDados;
	private JTextField tfId;
	private JTextField tfNome;
	private JTextField tfEmail;
	private JTextField tfSenha;
	
	public TelaGerenciadorJogadoresAdmin () {
		super(750, 400, new AdminController(), true, true, true, true);
		dados();
		setTitle("Painel do Administrador - Gerenciar Jogadores");
	}
	
	private void dados() {
		JPanel pEsquerda = new JPanel(new BorderLayout());
		pEsquerda.add(pTabela, BorderLayout.CENTER);
		pEsquerda.add(getPainelBotoes(), BorderLayout.SOUTH);
		add(pEsquerda, BorderLayout.CENTER);

		pDadosModificados = new JPanel(new BorderLayout());
		pDadosModificados.setOpaque(true);
		pDadosModificados.setBackground(Cores.MARROM_CLARO);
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
		lblTituloForm.setForeground(Cores.DOURADO);
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.gridwidth = 2;
		gbc.weightx = 1.0;
		pFormulario.add(lblTituloForm, gbc);
		gbc.gridwidth = 1;

		tfId = criarCampo(true);
//		tfId.setBackground(new Color(0xD7CCC8));
		tfNome = criarCampo(true);
		tfEmail = criarCampo(true);
		tfSenha = criarCampo(true);

		adicionarLinhaFormulario(pFormulario, gbc, 1, "ID:", tfId);
		adicionarLinhaFormulario(pFormulario, gbc, 2, "Nome:", tfNome);
		adicionarLinhaFormulario(pFormulario, gbc, 3, "E-mail:", tfEmail);
		adicionarLinhaFormulario(pFormulario, gbc, 4, "Nova Senha:", tfSenha);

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
		pBotoesDados.setBackground(Cores.MARROM_ESCURO);

		JButton btnSalvar = new JButton("Salvar Alterações");
		btnSalvar.setFont(new Font("Henny Penny", Font.PLAIN, 14));
		btnSalvar.setBackground(Cores.DOURADO);
		btnSalvar.setForeground(Cores.MARROM_ESCURO);
		btnSalvar.addActionListener(e -> salvarAlteracoes());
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
		lbl.setForeground(Cores.DOURADO);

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

	/*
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
	*/
	
	protected void tabela() {
		pTabela = new JPanel();
		pTabela.setLayout(new BorderLayout());
		pTabela.setBackground(Cores.VERDE_ESCURO);
		add(pTabela, BorderLayout.CENTER);
		
		String[] colunas = {"ID", "Nome", "E-mail", "É Admin?", "Tá Ativo?"};
		
		modeloTabela = new DefaultTableModel(colunas, 0) {
			public boolean isCellEditable (int linha, int coluna) {
				return false;
			}
		};
		
		tabela = new JTable(modeloTabela);
		tabela.setBackground(Cores.VERMELHO_TABELA); // fundo das celulas
		tabela.setGridColor(Cores.VERMELHO_TABELA); // cor das linhas do grid
		tabela.setSelectionBackground(Cores.VERMELHO_SELECAO); // cor da selecao
		tabela.setForeground(Cores.VINHO_ESCURO); // cor da fonte
		tabela.getTableHeader().setBackground(Cores.VERMELHO_CLARO); //cor do cabeçalho
		tabela.getTableHeader().setForeground(Cores.VINHO_ESCURO); // cor das letras do cabeçalho
		tabela.setFont(new Font("Henny Penny", Font.PLAIN, 12));
		tabela.getTableHeader().setFont(new Font("Henny Penny", Font.PLAIN, 14));
		
		/*
		// tirar linhas brancas do look and feel 
		TableCellRenderer base = tabela.getTableHeader().getDefaultRenderer();
		tabela.getTableHeader().setDefaultRenderer((table, value, isSelected, hasFocus, row, col) -> {
			JComponent c = (JComponent) base.getTableCellRendererComponent(
					table, value, isSelected, hasFocus, row, col);
			c.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Cores.VINHO_ESCURO));
			return c;
		});
		*/
		
		JScrollPane s = new JScrollPane(tabela);
		s.getViewport().setBackground(Cores.VERMELHO_CLARO); //cor do rolador
		s.setBackground(Cores.VERMELHO_ESCURO); // cor do fundo do scroll pane em si
		/*
		s.setBorder(BorderFactory.createEmptyBorder()); // tira a borda branca do look and feel
		// seta a nova cor do canto do look and feel
		JPanel canto = new JPanel();
		canto.setBackground(Cores.VERMELHO_TABELA);
		s.setCorner(JScrollPane.UPPER_RIGHT_CORNER, canto);
		*/
		
		pTabela.add(s, BorderLayout.CENTER);
		tabela.getSelectionModel().addListSelectionListener(ev -> {
			if (!ev.getValueIsAdjusting()) {
				preencherFormularioDaSelecao();
			}
		});
		label();
		
		botoes();
		// coresJOptionPane();
		carregarTabela();
		
	}
	
	private void label() {
		lblStatus = new JLabel("Aguardando atualização...");
		lblStatus.setFont(new Font("Henny Penny", Font.PLAIN, 14));
		lblStatus.setForeground(Cores.VERDE_CLARO);
		lblStatus.setHorizontalAlignment(SwingConstants.CENTER);
		pTabela.add(lblStatus, BorderLayout.NORTH);
	}
	
	protected void botoes() {
		int tamanhoFonte = 14;
		
		JButton btnAdmin = new JButton("Promover Admin");
		btnAdmin.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		btnAdmin.setBackground(Cores.DOURADO);
		btnAdmin.setForeground(Cores.MARROM_ESCURO);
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
		btnAtivo.setBackground(Cores.DOURADO);
		btnAtivo.setForeground(Cores.MARROM_ESCURO);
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
		btnAtualizar.setBackground(Cores.DOURADO);
		btnAtualizar.setForeground(Cores.MARROM_ESCURO);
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

	private void preencherFormularioDaSelecao() {
		int linha = tabela.getSelectedRow();
		if (linha == -1) {
			return;
		}
		tfId.setText(String.valueOf(modeloTabela.getValueAt(linha, 0)));
		tfNome.setText(String.valueOf(modeloTabela.getValueAt(linha, 1)));
		String email = String.valueOf(modeloTabela.getValueAt(linha, 2));
		tfEmail.setText("Sem E-mail".equals(email) ? "" : email);
		tfSenha.setText("");
	}

	private void salvarAlteracoes() {
		String idTexto = tfId.getText().trim();
		if (idTexto.isEmpty()) {
			int linha = tabela.getSelectedRow();
			if (linha != -1) {
				idTexto = String.valueOf(modeloTabela.getValueAt(linha, 0));
			}
		}
		if (idTexto.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Selecione um usuário na tabela ou informe o ID.");
			return;
		}

		int id;
		try {
			id = Integer.parseInt(idTexto);
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "ID inválido.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}

		try {
			boolean ok = getController().atualizarDadosUsuario(
					id,
					tfNome.getText(),
					tfEmail.getText(),
					tfSenha.getText()
			);
			if (!ok) {
				JOptionPane.showMessageDialog(this, "Não foi possível salvar a alteração.", "Erro", JOptionPane.ERROR_MESSAGE);
				return;
			}
			tfSenha.setText("");
			carregarTabela();
			selecionarLinhaPorId(id);
			JOptionPane.showMessageDialog(this, "Alterações salvas com sucesso!");
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void selecionarLinhaPorId(int id) {
		for (int i = 0; i < modeloTabela.getRowCount(); i++) {
			if (Integer.valueOf(id).equals(modeloTabela.getValueAt(i, 0))) {
				tabela.setRowSelectionInterval(i, i);
				return;
			}
		}
	}

}
