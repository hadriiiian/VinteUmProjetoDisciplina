package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import dados.Persistencia;
import logica.AuthService;
import modelo.Central;
import modelo.Usuario;

public class TelaBuscarJogadores extends TelaMesa{
	private static final long serialVersionUID = 1L;
	
	private Usuario usuario;
	private Persistencia persistencia = new Persistencia();
	private Central central;
	
	private JLabel lblStatus;
	
	private JPanel pBotoes;
	
	private JPanel pTabela;
	private DefaultTableModel modeloTabela;
	private JTable tabela;
	
	private JPanel pPesquisa;
	private JTextField tfBusca;
	private Usuario usuarioSelecionado;

	public TelaBuscarJogadores(Usuario usuario) {
		super(AuthService.padrao(), "Lista Jogadores", 840, 500);
		this.usuario = usuario;
		
		painelMesaFundo.setLayout(new BorderLayout());
		pesquisa();
		tabela();
	}
	
	private void label() {
		lblStatus = new JLabel("Aguardando atualização...");
		lblStatus.setFont(new Font("Henny Penny", Font.PLAIN, 14));
		lblStatus.setForeground(Cores.VERDE_TEXTO_STATUS);
		lblStatus.setHorizontalAlignment(SwingConstants.CENTER);
		add(lblStatus, BorderLayout.NORTH);
	}

	private void pesquisa() {
		pPesquisa = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
		pPesquisa.setBackground(Cores.VERMELHO_CLARO);
		
		tfBusca = new JTextField(20);
		tfBusca.setPreferredSize(new Dimension(250, 35));
		tfBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { 
            	carregarUsuarios(tfBusca.getText());
            }
            
            @Override
            public void removeUpdate(DocumentEvent e) { 
            	carregarUsuarios(tfBusca.getText());
            }
            
            @Override
            public void changedUpdate(DocumentEvent e) { 
            	carregarUsuarios(tfBusca.getText());
            }
        });
		pPesquisa.add(tfBusca);
		
		painelMesaFundo.add(pPesquisa, BorderLayout.NORTH);
	}

	private void tabela() {
		pTabela = new JPanel();
		pTabela.setLayout(new BorderLayout());
		pTabela.setBackground(Cores.VERDE_ESCURO);
		painelMesaFundo.add(pTabela, BorderLayout.CENTER);
		label();
		
		String[] colunas = {"Nome", "E-mail", "Posição Solo", "Posição Multiplayer", "Tá Ativo?"};
		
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
		tabela.setFont(new Font(FONTE, Font.PLAIN, 12));
		tabela.getTableHeader().setFont(new Font(FONTE, Font.PLAIN, 14));
		
		// tirar linhas brancas do look and feel 
		TableCellRenderer base = tabela.getTableHeader().getDefaultRenderer();
		tabela.getTableHeader().setDefaultRenderer((table, value, isSelected, hasFocus, row, col) -> {
			JComponent c = (JComponent) base.getTableCellRendererComponent(
					table, value, isSelected, hasFocus, row, col);
			c.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Cores.VINHO_ESCURO));
			return c;
		});
		
		JScrollPane s = new JScrollPane(tabela);
		s.getViewport().setBackground(Cores.VERMELHO_CLARO); //cor do rolador
		s.setBackground(Cores.VERMELHO_ESCURO); // cor do fundo do scroll pane em si
		s.setBorder(BorderFactory.createEmptyBorder()); // tira a borda branca do look and feel
		// seta a nova cor do canto do look and feel
		JPanel canto = new JPanel();
		canto.setBackground(Cores.VERMELHO_TABELA);
		s.setCorner(JScrollPane.UPPER_RIGHT_CORNER, canto);
		
		pTabela.add(s, BorderLayout.CENTER);
		carregarUsuarios("");
		botoes();
	}

	private void botoes() {
		pBotoes = new JPanel();
		pBotoes.setBackground(Cores.VERMELHO_BORDA_ABA);
		
		JButton abrir = botaoMesa("Abrir Perfil do Jogador");
		abrir.setFont(new Font(FONTE, Font.PLAIN, 14));
		abrir.setPreferredSize(new Dimension(180, 35));
		abrir.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int selecionada = tabela.getSelectedRow();
				boolean deuCerto = false;
				
				if (selecionada != -1) {
					int linha = tabela.convertRowIndexToModel(selecionada);
					
					String nome = (String) modeloTabela.getValueAt(linha, 0);
					usuarioSelecionado = nome == null || nome.isEmpty() || nome.isBlank() ? null : central.buscarPorNome(nome.trim());
					
					if (usuarioSelecionado == null) {
						String email = (String) modeloTabela.getValueAt(linha, 1);
						usuarioSelecionado = email == null || email.isEmpty() || email.isBlank() ? null : central.buscarPorEmail(email.trim());
						
						if (usuarioSelecionado == null)
							erro("Nenhum usuário encontrado.");
						else
							deuCerto = true;
					} else {						
						deuCerto = true;
					}
				} else {
					erro("Nenhum usuário selecionado.");
				}
				
				if (deuCerto) {
					new TelaOutroPerfil(usuarioSelecionado).setVisible(true);
				}
			}
		});
		pBotoes.add(abrir);
		
		JButton atualizar = botaoMesa("Atualizar");
		atualizar.setFont(new Font(FONTE, Font.PLAIN, 14));
		atualizar.setPreferredSize(new Dimension(115, 35));
		atualizar.addActionListener(e -> {
			carregarUsuarios("");
			atualizar.setText("Atualizado!");
			atualizar.setEnabled(false);
			Timer timer = new Timer(800, ev -> {
				atualizar.setText("Atualizar");
				atualizar.setEnabled(true);
			});
			timer.setRepeats(false);
			timer.start();
		});
		pBotoes.add(atualizar);
		
		painelMesaFundo.add(pBotoes, BorderLayout.SOUTH);
		
		JButton voltar = botaoMesa("Voltar");
		voltar.setFont(new Font(FONTE, Font.PLAIN, 16));
		voltar.setPreferredSize(new Dimension(100, 35));
		voltar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
				new TelaPrincipalLogada(usuario);
			}
		});
		pBotoes.add(voltar);
	}

	private void carregarUsuarios(String filtro) {
		modeloTabela.setRowCount(0);
		
		String f = filtro != null ? filtro.trim().toLowerCase() : "";
		central = persistencia.carregarCentral();
		
		List<Usuario> usuarios = central.getTodosJogadores();

		for (Usuario u: usuarios) {
			
			if (f.isEmpty() ||
					(u.getNome() != null && u.getNome().toLowerCase().contains(f)) ||
						(u.getEmail() != null && u.getEmail().toLowerCase().contains(f))) {
				String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
				lblStatus.setText("Atualizado às " + hora + " - " + usuarios.size() + " usuário(s)");
				
				int posicaoSolo = central.getPosicaoRankingSolo(u);
				int posicaoMultiplayer = central.getPosicaoRankingCompetitivo(u);
				
				Object[] linha = {
					u.getNome(),
					u.getEmail() == null || u.getEmail().isBlank() || u.getEmail().isEmpty() ? "Sem E-mail": u.getEmail(),
					posicaoSolo,
					posicaoMultiplayer,
					u.isAtivo() ? "Ativo" : "Inativado"
				};
				
				modeloTabela.addRow(linha);
			}
		}
		persistencia.salvarCentral(central);
	}

	public static void main(String[] args) {
		Usuario u = new Usuario(1, "João Silva", "joao.silva@email.com", 12, 8, 5, 250, "15/03/2025", "hash_senha_teste");
		new TelaBuscarJogadores(u).setVisible(true);
	}
}
