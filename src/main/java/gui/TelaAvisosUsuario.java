package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import dados.Persistencia;
import modelo.Aviso;
import modelo.Central;
import modelo.Usuario;

public class TelaAvisosUsuario extends JFrame {

	private static final long serialVersionUID = 1L;

	private Usuario usuarioLogado;
	private Persistencia persistencia;
	private Central centralAtual;
	private List<Aviso> avisosExibidos = new ArrayList<>();

	private DefaultTableModel modeloTabela;
	private JTable tabelaAvisos;
	private JTextArea areaTexto;
	private JLabel lblQuantidade;

	public TelaAvisosUsuario(Usuario usuarioLogado) {
		this.usuarioLogado = usuarioLogado;
		this.persistencia = new Persistencia();

		setTitle("Avisos");
		URL url = getClass().getResource("/icone_vinteum_transparente.png");
		if (url != null) {
			setIconImage(new ImageIcon(url).getImage());
		}

		setSize(780, 460);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLayout(new BorderLayout(10, 10));
		getContentPane().setBackground(Cores.VERDE_ESCURO);
		((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

		montarTela();
		carregarAvisos();
	}

	private void montarTela() {
		JLabel lblTitulo = new JLabel("Meus Avisos", SwingConstants.CENTER);
		lblTitulo.setFont(new Font("Henny Penny", Font.PLAIN, 20));
		lblTitulo.setForeground(Cores.DOURADO);
		add(lblTitulo, BorderLayout.NORTH);

		modeloTabela = new DefaultTableModel(new String[] { "Data", "Título", "Status" }, 0);
		tabelaAvisos = new JTable(modeloTabela);
		tabelaAvisos.setDefaultEditor(Object.class, null);
		tabelaAvisos.setBackground(Cores.VERMELHO_TABELA);
		tabelaAvisos.setForeground(Cores.VINHO_ESCURO);
		tabelaAvisos.setSelectionBackground(Cores.VERMELHO_SELECAO);
		tabelaAvisos.getTableHeader().setBackground(Cores.VERMELHO_CLARO);
		tabelaAvisos.getTableHeader().setForeground(Cores.VINHO_ESCURO);

		tabelaAvisos.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				lerAvisoSelecionado();
			}
		});

		JPanel painelTabela = new JPanel(new BorderLayout(0, 6));
		painelTabela.setBackground(Cores.MARROM_CLARO);
		TitledBorder bordaTabela = BorderFactory.createTitledBorder(
				BorderFactory.createLineBorder(Cores.DOURADO, 1),
				"Avisos recebidos"
		);
		bordaTabela.setTitleFont(new Font("Henny Penny", Font.PLAIN, 13));
		bordaTabela.setTitleColor(Cores.DOURADO);
		painelTabela.setBorder(BorderFactory.createCompoundBorder(bordaTabela, BorderFactory.createEmptyBorder(6, 8, 6, 8)));
		painelTabela.add(new JScrollPane(tabelaAvisos), BorderLayout.CENTER);

		lblQuantidade = new JLabel("0 aviso(s)", SwingConstants.CENTER);
		lblQuantidade.setFont(new Font("Henny Penny", Font.PLAIN, 13));
		lblQuantidade.setForeground(Cores.DOURADO);
		painelTabela.add(lblQuantidade, BorderLayout.SOUTH);

		areaTexto = new JTextArea(4, 30);
		areaTexto.setEditable(false);
		areaTexto.setLineWrap(true);
		areaTexto.setWrapStyleWord(true);
		areaTexto.setFont(new Font("SansSerif", Font.PLAIN, 13));
		areaTexto.setBackground(Cores.BRANCO);
		areaTexto.setForeground(Cores.VINHO_ESCURO);

		JPanel painelLeitura = new JPanel(new BorderLayout());
		painelLeitura.setBackground(Cores.MARROM_CLARO);
		TitledBorder bordaLeitura = BorderFactory.createTitledBorder(
				BorderFactory.createLineBorder(Cores.DOURADO, 1),
				"Mensagem completa"
		);
		bordaLeitura.setTitleFont(new Font("Henny Penny", Font.PLAIN, 13));
		bordaLeitura.setTitleColor(Cores.DOURADO);
		painelLeitura.setBorder(BorderFactory.createCompoundBorder(bordaLeitura, BorderFactory.createEmptyBorder(4, 8, 4, 8)));
		painelLeitura.add(new JScrollPane(areaTexto), BorderLayout.CENTER);

		JPanel centro = new JPanel(new BorderLayout(8, 8));
		centro.setOpaque(false);
		centro.add(painelTabela, BorderLayout.CENTER);
		centro.add(painelLeitura, BorderLayout.SOUTH);
		add(centro, BorderLayout.CENTER);

		JButton btnAtualizar = new JButton("Atualizar");
		btnAtualizar.setFont(new Font("Henny Penny", Font.PLAIN, 14));
		btnAtualizar.setBackground(Cores.DOURADO);
		btnAtualizar.setForeground(Cores.MARROM_ESCURO);
		btnAtualizar.addActionListener(e -> carregarAvisos());

		JButton btnFechar = new JButton("Fechar");
		btnFechar.setFont(new Font("Henny Penny", Font.PLAIN, 14));
		btnFechar.setBackground(Cores.DOURADO);
		btnFechar.setForeground(Cores.MARROM_ESCURO);
		btnFechar.addActionListener(e -> dispose());

		JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		rodape.setOpaque(false);
		rodape.add(btnAtualizar);
		rodape.add(btnFechar);
		add(rodape, BorderLayout.SOUTH);
	}

	private void carregarAvisos() {
		avisosExibidos.clear();
		modeloTabela.setRowCount(0);
		areaTexto.setText("");

		if (usuarioLogado == null) {
			lblQuantidade.setText("0 aviso(s)");
			return;
		}

		centralAtual = persistencia.carregarCentral();
		List<Aviso> todosAvisos = centralAtual.getAvisos();

		if (todosAvisos != null) {
			for (Aviso aviso : todosAvisos) {
				if (aviso != null && pertenceAoUsuario(aviso, usuarioLogado.getId())) {
					avisosExibidos.add(aviso);
					String data = aviso.getDataEnvio() != null ? aviso.getDataEnvio() : "";
					String titulo = aviso.getTitulo() != null ? aviso.getTitulo() : "Aviso";
					String status = aviso.getStatus() != null ? aviso.getStatus() : "ENVIADO";
					modeloTabela.addRow(new Object[] { data, titulo, status });
				}
			}
		}

		lblQuantidade.setText(avisosExibidos.size() + " aviso(s)");
		if (!avisosExibidos.isEmpty()) {
			tabelaAvisos.setRowSelectionInterval(0, 0);
		}
	}

	private void lerAvisoSelecionado() {
		int linha = tabelaAvisos.getSelectedRow();
		if (linha < 0 || linha >= avisosExibidos.size()) {
			areaTexto.setText("");
			return;
		}

		Aviso aviso = avisosExibidos.get(linha);
		boolean mudou = false;

		if (!"LIDO".equalsIgnoreCase(aviso.getStatus())) {
			aviso.setStatus("LIDO");
			mudou = true;
		}

		if (aviso.getDataVisto() == null || aviso.getDataVisto().trim().isEmpty()) {
			String agora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
			aviso.setDataVisto(agora);
			mudou = true;
		}

		if (mudou) {
			modeloTabela.setValueAt(aviso.getStatus(), linha, 2);
			persistencia.salvarCentral(centralAtual);
		}

		String titulo = aviso.getTitulo() != null ? aviso.getTitulo() : "Aviso";
		String dataEnvio = aviso.getDataEnvio() != null ? aviso.getDataEnvio() : "-";
		String dataVisto = aviso.getDataVisto() != null ? aviso.getDataVisto() : "-";
		String mensagem = aviso.getMensagem() != null ? aviso.getMensagem() : "";

		areaTexto.setText(
				titulo + "\n" +
				"Enviado em: " + dataEnvio + " | Visto em: " + dataVisto + "\n\n" +
				mensagem
		);
	}

	private boolean pertenceAoUsuario(Aviso aviso, int idUsuario) {
		if (aviso.isParaTodos()) {
			return true;
		}
		Integer destino = aviso.getIdJogadorDestino();
		return destino != null && destino == idUsuario;
	}
	
	public static void main(String[] args) {
		new TelaAvisosUsuario(null);
	}
}