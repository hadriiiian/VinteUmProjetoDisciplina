package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import dados.Persistencia;
import logica.AdminController;
import modelo.Central;
import modelo.Partida;
import modelo.PartidaMultiplayer;
import modelo.Resultado;

public class TelaHistoricoPartidasAdmin extends TelaTabelaAdmin {

	private static final long serialVersionUID = 1L;

	private final Persistencia persistencia;
	private DefaultTableModel modeloTabela;
	private JTable tabelaPartidas;

	private JTextField txtBuscaNome;
	private JTextField txtBuscaIdUsuario;
	private JComboBox<String> cbModo;
	private JComboBox<String> cbResultado;
	private JLabel lblResumo;

	private List<Partida> todasPartidasSolo = new ArrayList<>();
	private List<PartidaMultiplayer> todasPartidasMulti = new ArrayList<>();

	public TelaHistoricoPartidasAdmin() {
		this(new AdminController());
	}

	public TelaHistoricoPartidasAdmin(AdminController controller) {
		super(1160, 540, controller != null ? controller : new AdminController(), true, false, false, false, Cores.VERDE_ESCURO);
		this.persistencia = new Persistencia();
		setTitle("Painel Administrativo - Histórico de Partidas");
		botoes();
		carregarDadosDoArquivo();
		aplicarFiltros(false);
		revalidate();
		repaint();
	}

	@Override
	protected void tabela() {
		pTabela = new JPanel(new BorderLayout(8, 8));
		pTabela.setBackground(corFundo);
		add(pTabela, BorderLayout.CENTER);

		pTabela.add(criarBarraFiltros(), BorderLayout.NORTH);

		String[] colunas = {
				"ID",
				"Modo",
				"Jogador(es)",
				"Data / Hora",
				"Aposta",
				"Pontuação",
				"Resultado",
				"Variação Fichas"
		};

		modeloTabela = new DefaultTableModel(colunas, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		tabelaPartidas = new JTable(modeloTabela);
		tabelaPartidas.setBackground(Cores.VERMELHO_TABELA);
		tabelaPartidas.setGridColor(Cores.VERMELHO_TABELA);
		tabelaPartidas.setSelectionBackground(Cores.VERMELHO_SELECAO);
		tabelaPartidas.setForeground(Cores.VINHO_ESCURO);
		tabelaPartidas.getTableHeader().setBackground(Cores.VERMELHO_CLARO);
		tabelaPartidas.getTableHeader().setForeground(Cores.VINHO_ESCURO);
		tabelaPartidas.setFont(new Font("Henny Penny", Font.PLAIN, 12));
		tabelaPartidas.getTableHeader().setFont(new Font("Henny Penny", Font.PLAIN, 13));

		JScrollPane scroll = new JScrollPane(tabelaPartidas);
		scroll.getViewport().setBackground(Cores.VERMELHO_CLARO);
		pTabela.add(scroll, BorderLayout.CENTER);

		lblResumo = new JLabel("0 partida(s) exibida(s)", SwingConstants.CENTER);
		lblResumo.setFont(new Font("Henny Penny", Font.PLAIN, 13));
		lblResumo.setForeground(Cores.VERDE_CLARO);
		pTabela.add(lblResumo, BorderLayout.SOUTH);
	}

	private JPanel criarBarraFiltros() {
		JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
		painel.setBackground(Cores.MARROM_CLARO);

		JLabel lblNome = new JLabel("Jogador:");
		lblNome.setFont(new Font("Henny Penny", Font.PLAIN, 13));
		lblNome.setForeground(Cores.DOURADO);

		txtBuscaNome = new JTextField(14);
		txtBuscaNome.setFont(new Font("SansSerif", Font.PLAIN, 13));
		txtBuscaNome.addActionListener(e -> aplicarFiltros(true));

		JLabel lblIdUsuario = new JLabel("ID Usuário:");
		lblIdUsuario.setFont(new Font("Henny Penny", Font.PLAIN, 13));
		lblIdUsuario.setForeground(Cores.DOURADO);

		txtBuscaIdUsuario = new JTextField(7);
		txtBuscaIdUsuario.setFont(new Font("SansSerif", Font.PLAIN, 13));
		txtBuscaIdUsuario.addActionListener(e -> aplicarFiltros(true));

		JLabel lblModo = new JLabel("Modo:");
		lblModo.setFont(new Font("Henny Penny", Font.PLAIN, 13));
		lblModo.setForeground(Cores.DOURADO);

		cbModo = new JComboBox<>(new String[] { "Todos", "Solo", "Multiplayer" });
		cbModo.setFont(new Font("SansSerif", Font.PLAIN, 13));
		cbModo.setBackground(Cores.BRANCO);
		cbModo.addActionListener(e -> aplicarFiltros(false));

		JLabel lblRes = new JLabel("Resultado:");
		lblRes.setFont(new Font("Henny Penny", Font.PLAIN, 13));
		lblRes.setForeground(Cores.DOURADO);

		cbResultado = new JComboBox<>(new String[] { "Todos", "VITORIA", "EMPATE", "DERROTA" });
		cbResultado.setFont(new Font("SansSerif", Font.PLAIN, 13));
		cbResultado.setBackground(Cores.BRANCO);
		cbResultado.addActionListener(e -> aplicarFiltros(false));

		painel.add(lblNome);
		painel.add(txtBuscaNome);
		painel.add(lblIdUsuario);
		painel.add(txtBuscaIdUsuario);
		painel.add(lblModo);
		painel.add(cbModo);
		painel.add(lblRes);
		painel.add(cbResultado);

		return painel;
	}

	@Override
	protected void botoes() {
		int tamanhoFonte = 14;

		JButton btnFiltrar = criarBotao("Filtrar", tamanhoFonte);
		btnFiltrar.addActionListener(e -> aplicarFiltros(true));

		JButton btnLimpar = criarBotao("Limpar", tamanhoFonte);
		btnLimpar.addActionListener(e -> {
			txtBuscaNome.setText("");
			txtBuscaIdUsuario.setText("");
			cbModo.setSelectedIndex(0);
			cbResultado.setSelectedIndex(0);
			aplicarFiltros(false);
		});

		JButton btnAtualizar = criarBotao("Atualizar", tamanhoFonte);
		btnAtualizar.addActionListener(e -> {
			carregarDadosDoArquivo();
			aplicarFiltros(false);
		});

		getPainelBotoes().removeAll();
		getPainelBotoes().add(btnFiltrar);
		getPainelBotoes().add(btnLimpar);
		getPainelBotoes().add(btnAtualizar);
		getPainelBotoes().revalidate();
		getPainelBotoes().repaint();
	}

	private JButton criarBotao(String texto, int tamanhoFonte) {
		JButton btn = new JButton(texto);
		btn.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		btn.setBackground(Cores.DOURADO);
		btn.setForeground(Cores.MARROM_ESCURO);
		return btn;
	}

	private void carregarDadosDoArquivo() {
		Persistencia p = persistencia != null ? persistencia : new Persistencia();
		Central central = p.carregarCentral();

		todasPartidasSolo = new ArrayList<>();
		todasPartidasMulti = new ArrayList<>();

		if (central.getPartidas() != null) {
			for (Partida partida : central.getPartidas()) {
				if (partida != null && !(partida instanceof PartidaMultiplayer)) {
					todasPartidasSolo.add(partida);
				}
			}
		}

		if (central.getPartidasMultiplayer() != null) {
			for (PartidaMultiplayer pm : central.getPartidasMultiplayer()) {
				if (pm != null) {
					todasPartidasMulti.add(pm);
				}
			}
		}
	}

	private void aplicarFiltros(boolean alertarIdInvalido) {
		if (modeloTabela == null) {
			return;
		}

		modeloTabela.setRowCount(0);

		String termoNome = txtBuscaNome != null ? txtBuscaNome.getText().trim().toLowerCase(Locale.ROOT) : "";
		Integer idUsuarioFiltro = null;
		String textoIdUsuario = txtBuscaIdUsuario != null ? txtBuscaIdUsuario.getText().trim() : "";

		if (!textoIdUsuario.isEmpty()) {
			try {
				idUsuarioFiltro = Integer.parseInt(textoIdUsuario);
			} catch (NumberFormatException ex) {
				if (alertarIdInvalido) {
					JOptionPane.showMessageDialog(
							this,
							"Digite apenas um número válido para o ID do usuário.",
							"ID inválido",
							JOptionPane.WARNING_MESSAGE
					);
				}
				if (lblResumo != null) {
					lblResumo.setText("0 partida(s) encontrada(s)");
				}
				return;
			}
		}

		String modoSelecionado = cbModo != null ? (String) cbModo.getSelectedItem() : "Todos";
		String resultadoSelecionado = cbResultado != null ? (String) cbResultado.getSelectedItem() : "Todos";

		int exibidas = 0;

		if ("Todos".equals(modoSelecionado) || "Solo".equals(modoSelecionado)) {
			for (Partida p : todasPartidasSolo) {
				if (idUsuarioFiltro != null && p.getUsuarioId() != idUsuarioFiltro) {
					continue;
				}

				String nomeJog = p.getNomeUsuario() != null ? p.getNomeUsuario() : ("ID " + p.getUsuarioId());
				Resultado res = p.getResultado();
				String resTexto = res != null ? res.name() : "-";

				if (!termoNome.isEmpty() && !nomeJog.toLowerCase(Locale.ROOT).contains(termoNome)) {
					continue;
				}
				if (!"Todos".equals(resultadoSelecionado) && !resultadoSelecionado.equalsIgnoreCase(resTexto)) {
					continue;
				}

				String pontuacao = p.getPontosJogador() + " vs " + p.getPontosBanca() + " (Banca)";
				String variacao = (p.getVariacaoFichas() >= 0 ? "+" : "") + p.getVariacaoFichas();

				modeloTabela.addRow(new Object[] {
						p.getId(),
						"Solo",
						nomeJog,
						p.getDataHora(),
						p.getValorAposta(),
						pontuacao,
						resTexto,
						variacao
				});
				exibidas++;
			}
		}

		if ("Todos".equals(modoSelecionado) || "Multiplayer".equals(modoSelecionado)) {
			for (PartidaMultiplayer pm : todasPartidasMulti) {
				if (idUsuarioFiltro != null && (pm.getIdsJogadores() == null || !pm.getIdsJogadores().contains(idUsuarioFiltro))) {
					continue;
				}

				List<String> nomes = pm.getNomesJogadores();
				String jogadoresTexto = (nomes != null && !nomes.isEmpty())
						? String.join(", ", nomes)
						: "Multiplayer";

				String resTexto = pm.isEmpate()
						? "EMPATE"
						: (pm.getIdsVencedores() != null && !pm.getIdsVencedores().isEmpty() ? "VITORIA" : "-");

				if (!termoNome.isEmpty() && !jogadoresTexto.toLowerCase(Locale.ROOT).contains(termoNome)) {
					continue;
				}
				if (!"Todos".equals(resultadoSelecionado) && !resultadoSelecionado.equalsIgnoreCase(resTexto)) {
					continue;
				}

				String placar = montarPlacarMultiplayer(pm);
				modeloTabela.addRow(new Object[] {
						pm.getId(),
						"Multiplayer",
						jogadoresTexto,
						pm.getDataHora(),
						pm.getValorAposta(),
						placar,
						resTexto,
						"0"
				});
				exibidas++;
			}
		}

		if (lblResumo != null) {
			lblResumo.setText(exibidas + " partida(s) encontrada(s)");
		}
	}

	private String montarPlacarMultiplayer(PartidaMultiplayer pm) {
		List<String> nomes = pm.getNomesJogadores();
		List<Integer> pts = pm.getPontuacoes();
		if (nomes == null || nomes.isEmpty()) {
			return "-";
		}
		List<String> partes = new ArrayList<>();
		for (int i = 0; i < nomes.size(); i++) {
			int ponto = (pts != null && i < pts.size()) ? pts.get(i) : 0;
			partes.add(nomes.get(i) + ": " + ponto);
		}
		return String.join(" | ", partes);
	}

	public static void main(String[] args) {
		new TelaHistoricoPartidasAdmin().setVisible(true);
	}
}