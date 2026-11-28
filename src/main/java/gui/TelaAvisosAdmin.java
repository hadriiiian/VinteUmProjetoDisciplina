package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.net.URL;
import java.util.List;
import java.util.NoSuchElementException;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import dados.Persistencia;
import logica.AdminController;
import modelo.Aviso;
import modelo.Central;
import modelo.Usuario;

public class TelaAvisosAdmin extends JFrame{
	
	private AdminController controller;
	private Persistencia persistencia;
	
	private JTextField txtTitulo;
	private JComboBox<DestinoItem> cbDestinatario;
	private JTextArea txtMensagem;
	private DefaultTableModel modeloAvisos;
	private JTable tabelaAvisos;
	
	public static class DestinoItem {
		final Integer id;
		final String rotulo;
		
		DestinoItem(Integer id, String rotulo) {
			this.id = id;
			this.rotulo = rotulo;
		}
		
		public String toString( ) {
			return rotulo;
		}
	}
	
	public TelaAvisosAdmin() {
		this(new AdminController());
	}
	
	public TelaAvisosAdmin(AdminController controller) {
		this.controller = controller != null ? controller : new AdminController();
		this.persistencia = new Persistencia();

		setTitle("Painel do Administrador - Avisos");
		URL url = getClass().getResource("/icone_vinteum_transparente.png");
		if (url != null) {
			setIconImage(new ImageIcon(url).getImage());
		}
		setSize(820, 560);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLayout(new BorderLayout(10, 10));
		getContentPane().setBackground(Cores.VERDE_ESCURO);
		((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

		montarLayout();
		carregarDestinatarios();
		carregarTabelaAvisos();
	}
	
	private void montarLayout() {
		JLabel lblTopo = new JLabel("Envio e Acompanhamento de Avisos", SwingConstants.CENTER);
		lblTopo.setFont(new Font("Henny Penny", Font.PLAIN, 20));
		lblTopo.setForeground(Cores.DOURADO);
		add(lblTopo, BorderLayout.NORTH);
		
		
		JPanel pCentro = new JPanel(new BorderLayout(10, 10));
		pCentro.setOpaque(false);
		pCentro.add(criarPainelFormulario(), BorderLayout.NORTH);
		pCentro.add(criarPainelTabela(), BorderLayout.CENTER);
		add(pCentro, BorderLayout.CENTER);
		
		JPanel pRodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		pRodape.setOpaque(false);
		
		JButton btnFechar = new JButton("Fechar");
		btnFechar.setFont(new Font("Henny Penny", Font.PLAIN, 14));
		btnFechar.setBackground(Cores.DOURADO);
		btnFechar.setForeground(Cores.MARROM_ESCURO);
		btnFechar.addActionListener(e -> dispose());
		
		pRodape.add(btnFechar);
		add(pRodape, BorderLayout.SOUTH);
		
	}
		
	private JPanel criarPainelFormulario() {
		JPanel painel = new JPanel(new BorderLayout(8, 8));
		painel.setBackground(Cores.MARROM_CLARO);
		TitledBorder borda = BorderFactory.createTitledBorder(
				BorderFactory.createLineBorder(Cores.DOURADO, 1),
				"Cadastrar e Enviar Novo Aviso"
				);
		borda.setTitleFont(new Font("Henny Penny", Font.PLAIN, 14));
		borda.setTitleColor(Cores.DOURADO);
		painel.setBorder(BorderFactory.createCompoundBorder(
				borda,
				BorderFactory.createEmptyBorder(8, 10, 8, 10)
				));

		JLabel lblTitulo = new JLabel("Título:");
		lblTitulo.setFont(new Font("Henny Penny", Font.PLAIN, 13));
		lblTitulo.setForeground(Cores.DOURADO);

		txtTitulo = new JTextField();
		txtTitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));

		JPanel linhaTitulo = new JPanel(new BorderLayout(8, 0));
		linhaTitulo.setOpaque(false);
		linhaTitulo.add(lblTitulo, BorderLayout.WEST);
		linhaTitulo.add(txtTitulo, BorderLayout.CENTER);

		// meio (CENTER): destinatario em cima e mensagem ocupando o resto
		JLabel lblDest = new JLabel("Destinatário:");
		lblDest.setFont(new Font("Henny Penny", Font.PLAIN, 13));
		lblDest.setForeground(Cores.DOURADO);

		cbDestinatario = new JComboBox<>();
		cbDestinatario.setFont(new Font("SansSerif", Font.PLAIN, 13));
		cbDestinatario.setBackground(Cores.BRANCO);

		JPanel linhaDestino = new JPanel(new BorderLayout(8, 0));
		linhaDestino.setOpaque(false);
		linhaDestino.add(lblDest, BorderLayout.WEST);
		linhaDestino.add(cbDestinatario, BorderLayout.CENTER);

		JLabel lblMsg = new JLabel("Mensagem:");
		lblMsg.setFont(new Font("Henny Penny", Font.PLAIN, 13));
		lblMsg.setForeground(Cores.DOURADO);

		txtMensagem = new JTextArea(3, 30);
		txtMensagem.setFont(new Font("SansSerif", Font.PLAIN, 13));
		txtMensagem.setLineWrap(true);
		txtMensagem.setWrapStyleWord(true);
		JScrollPane scrollMsg = new JScrollPane(txtMensagem);
		scrollMsg.setPreferredSize(new Dimension(300, 72));

		JPanel blocoMensagem = new JPanel(new BorderLayout(0, 4));
		blocoMensagem.setOpaque(false);
		blocoMensagem.add(lblMsg, BorderLayout.NORTH);
		blocoMensagem.add(scrollMsg, BorderLayout.CENTER);

		JPanel meio = new JPanel(new BorderLayout(0, 8));
		meio.setOpaque(false);
		meio.add(linhaDestino, BorderLayout.NORTH);
		meio.add(blocoMensagem, BorderLayout.CENTER);

		// rodapé do formulário (SOUTH) - botão enviar aviso
		JButton btnEnviar = new JButton("Enviar Aviso");
		btnEnviar.setFont(new Font("Henny Penny", Font.PLAIN, 14));
		btnEnviar.setBackground(Cores.DOURADO);
		btnEnviar.setForeground(Cores.MARROM_ESCURO);
		btnEnviar.addActionListener(e -> enviarAviso());

		JPanel rodapeForm = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		rodapeForm.setOpaque(false);
		rodapeForm.add(btnEnviar);

		painel.add(linhaTitulo, BorderLayout.NORTH);
		painel.add(meio, BorderLayout.CENTER);
		painel.add(rodapeForm, BorderLayout.SOUTH);

		return painel;
	}
	
	private JPanel criarPainelTabela() {
		JPanel painel = new JPanel(new BorderLayout());
		painel.setBackground(Cores.MARROM_CLARO);
		TitledBorder borda = BorderFactory.createTitledBorder(
				BorderFactory.createLineBorder(Cores.DOURADO, 1),
				"Avisos enviados");
				
		borda.setTitleFont(new Font("Henny Penny", Font.PLAIN, 14));
		borda.setTitleColor(Cores.DOURADO);
		painel.setBorder(BorderFactory.createCompoundBorder(
				borda,
				BorderFactory.createEmptyBorder(8, 10, 8, 10)
				));
		
	String[] colunas = {"ID", "Titulo", "Destinatario", "Data de Envio", "Status"};
	modeloAvisos = new DefaultTableModel(colunas, 0) {
	
		public boolean isCellEditable(int linha, int coluna) {
			return false;
		}
	};
	
	tabelaAvisos = new JTable(modeloAvisos);
	tabelaAvisos.setBackground(Cores.VERMELHO_TABELA);
	tabelaAvisos.setGridColor(Cores.VERMELHO_TABELA);
	tabelaAvisos.setSelectionBackground(Cores.VERMELHO_SELECAO);
	tabelaAvisos.setForeground(Cores.VINHO_ESCURO);
	tabelaAvisos.getTableHeader().setBackground(Cores.VERMELHO_CLARO);
	tabelaAvisos.getTableHeader().setForeground(Cores.VINHO_ESCURO);
	tabelaAvisos.setFont(new Font("Henny Penny", Font.PLAIN, 12));
	tabelaAvisos.getTableHeader().setFont(new Font("Henny Penny", Font.PLAIN, 13));
				
	JScrollPane scroll = new JScrollPane(tabelaAvisos);
	scroll.getViewport().setBackground(Cores.VERMELHO_CLARO);
	scroll.setBorder(BorderFactory.createLineBorder(Cores.VINHO_ESCURO, 1));
	painel.add(scroll, BorderLayout.CENTER);
	
	return painel;
	}
	
	private void carregarDestinatarios() {
		cbDestinatario.removeAllItems();
		cbDestinatario.addItem(new DestinoItem(null, "Todos os jogadores"));
		try {
			List<Usuario> usuarios = controller.listarUsuarios();
			if(usuarios != null) {
				for(Usuario u : usuarios) {
					if(u != null) {
						String destino = u.getNome() + " (ID " + u.getId() + ")";
						cbDestinatario.addItem(new DestinoItem(u.getId(), destino));
					}
				}
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(
					this,
					"Erro ao carregar jogadores: " + ex.getMessage(),
					"Aviso",
					JOptionPane.WARNING_MESSAGE
					);
		}
	}
	
	private void carregarTabelaAvisos() {
		modeloAvisos.setRowCount(0);
		Central central = persistencia.carregarCentral();
		List<Aviso> avisos = central.getAvisos();
		if(avisos == null) {
			return;
		}
		
		for (Aviso a : avisos) {
			if (a == null) {
				continue;
			}
			String nomeDest = "Todos os jogadores";
			if (a.getIdJogadorDestino() != null) {
				Usuario u = central.buscarPorId(a.getIdJogadorDestino());
				nomeDest = u != null ? u.getNome() + " (ID " + u.getId() + ")" : "ID " + a.getIdJogadorDestino();
			}
			modeloAvisos.addRow(new Object[] {
				a.getId(),
				a.getTitulo(),
				nomeDest,
				a.getDataEnvio(),
				a.getStatus()
			});
		}
		
	}
	
	private void enviarAviso() {
		String titulo = txtTitulo.getText();
		String mensagem = txtMensagem.getText();
		DestinoItem selecionado = (DestinoItem) cbDestinatario.getSelectedItem();
		Integer idDestino = selecionado != null ? selecionado.id : null;
		
		try {
			boolean salvou = controller.enviarAviso(titulo, mensagem, idDestino);
			if(salvou) {
				txtTitulo.setText("");
				txtMensagem.setText("");
				cbDestinatario.setSelectedIndex(0);
				carregarTabelaAvisos();
				JOptionPane.showMessageDialog(
						this, 
						"Aviso enviado e salvo com sucesso!",
						"Sucesso",
						JOptionPane.INFORMATION_MESSAGE
						);
			} else {
					JOptionPane.showMessageDialog(
							this,
							"Não foi possivel salvar o aviso.",
							"Erro",
							JOptionPane.ERROR_MESSAGE
							);
			}
		} catch (IllegalArgumentException | NoSuchElementException ex) {
			JOptionPane.showMessageDialog(
					this, 
					ex.getMessage(),
					"Atençaõ",
					JOptionPane.WARNING_MESSAGE
					);
		}
	}
	public static void main(String[] args) {
		new TelaAvisosAdmin().setVisible(true);
	}
}
