package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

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
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import dados.Persistencia;
import modelo.Central;
import modelo.Partida;
import modelo.PartidaMultiplayer;
import modelo.Resultado;
import modelo.Usuario;

public class TelaHistoricoUsuario extends JFrame {

	private static final long serialVersionUID = 1L;

	private Usuario usuarioLogado;
	private Persistencia persistencia;

	private DefaultTableModel modeloTabela;
	private JTable tabelaPartidas;
	private JTextField txtBuscaId;
	private JComboBox<String> cbModo;
	private JComboBox<String> cbResultado;
	private JLabel lblResumo;

	private List<Partida> partidasSoloUsuario = new ArrayList<>();
	private List<PartidaMultiplayer> partidasMultiUsuario = new ArrayList<>();

	public TelaHistoricoUsuario(Usuario usuarioLogado) {
		this.usuarioLogado = usuarioLogado;
		this.persistencia = new Persistencia();

		String nomeJog = (usuarioLogado != null && usuarioLogado.getNome() != null)
				? usuarioLogado.getNome()
				: "Jogador";
		setTitle("Histórico de Partidas - " + nomeJog);

		URL url = getClass().getResource("/icone_vinteum_transparente.png");
		if (url != null) {
			setIconImage(new ImageIcon(url).getImage());
		}

		setSize(980, 520);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLayout(new BorderLayout(10, 10));
		getContentPane().setBackground(Cores.VERDE_ESCURO);
		((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

		montarLayout();
		carregarPartidasDoUsuario();
		aplicarFiltros(false);
	}

	private void montarLayout() {
		JLabel lblTopo = new JLabel("Meu Histórico de Partidas", SwingConstants.CENTER);
		lblTopo.setFont(new Font("Henny Penny", Font.PLAIN, 20));
		lblTopo.setForeground(Cores.DOURADO);
		add(lblTopo, BorderLayout.NORTH);

		JPanel pCentro = new JPanel(new BorderLayout(8, 8));
		pCentro.setOpaque(false);
		pCentro.add(criarBarraPesquisaEFiltros(), BorderLayout.NORTH);
		pCentro.add(criarPainelTabela(), BorderLayout.CENTER);
		add(pCentro, BorderLayout.CENTER);

		JPanel pRodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		pRodape.setOpaque(false);

		JButton btnPesquisar = criarBotao("Pesquisar");
		btnPesquisar.addActionListener(e -> aplicarFiltros(true));

		JButton btnLimpar = criarBotao("Limpar");
		btnLimpar.addActionListener(e -> {
			txtBuscaId.setText("");
			cbModo.setSelectedIndex(0);
			cbResultado.setSelectedIndex(0);
			aplicarFiltros(false);
		});

		JButton btnAtualizar = criarBotao("Atualizar");
		btnAtualizar.addActionListener(e -> {
			carregarPartidasDoUsuario();
			aplicarFiltros(false);
		});

		JButton btnFechar = criarBotao("Fechar");
		btnFechar.addActionListener(e -> dispose());

		pRodape.add(btnPesquisar);
		pRodape.add(btnLimpar);
		pRodape.add(btnAtualizar);
		pRodape.add(btnFechar);
		add(pRodape, BorderLayout.SOUTH);
	}

	private JPanel criarBarraPesquisaEFiltros() {
		JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
		painel.setBackground(Cores.MARROM_CLARO);
		TitledBorder borda = BorderFactory.createTitledBorder(
				BorderFactory.createLineBorder(Cores.DOURADO, 1),
				"Pesquisa por ID e Filtros"
		);
		borda.setTitleFont(new Font("Henny Penny", Font.PLAIN, 13));
		borda.setTitleColor(Cores.DOURADO);
		painel.setBorder(BorderFactory.createCompoundBorder(
				borda,
				BorderFactory.createEmptyBorder(4, 8, 4, 8)
		));

		JLabel lblId = new JLabel("ID da Partida:");
		lblId.setFont(new Font("Henny Penny", Font.PLAIN, 13));
		lblId.setForeground(Cores.DOURADO);

		txtBuscaId = new JTextField(10);
		txtBuscaId.setFont(new Font("SansSerif", Font.PLAIN, 13));
		txtBuscaId.addActionListener(e -> aplicarFiltros(true));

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

		painel.add(lblId);
		painel.add(txtBuscaId);
		painel.add(lblModo);
		painel.add(cbModo);
		painel.add(lblRes);
		painel.add(cbResultado);

		return painel;
	}

	private JPanel criarPainelTabela() {
		JPanel painel = new JPanel(new BorderLayout(0, 6));
		painel.setBackground(Cores.MARROM_CLARO);
		TitledBorder borda = BorderFactory.createTitledBorder(
				BorderFactory.createLineBorder(Cores.DOURADO, 1),
				"Partidas realizadas"
		);
		borda.setTitleFont(new Font("Henny Penny", Font.PLAIN, 14));
		borda.setTitleColor(Cores.DOURADO);
		painel.setBorder(BorderFactory.createCompoundBorder(
				borda,
				BorderFactory.createEmptyBorder(8, 10, 8, 10)
		));

		String[] colunas = {
				"ID",
				"Modo",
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
		scroll.setBorder(BorderFactory.createLineBorder(Cores.VINHO_ESCURO, 1));
		painel.add(scroll, BorderLayout.CENTER);

		lblResumo = new JLabel("0 partida(s) exibida(s)", SwingConstants.CENTER);
		lblResumo.setFont(new Font("Henny Penny", Font.PLAIN, 13));
		lblResumo.setForeground(Cores.DOURADO);
		painel.add(lblResumo, BorderLayout.SOUTH);

		return painel;
	}

	private JButton criarBotao(String texto) {
		JButton btn = new JButton(texto);
		btn.setFont(new Font("Henny Penny", Font.PLAIN, 14));
		btn.setBackground(Cores.DOURADO);
		btn.setForeground(Cores.MARROM_ESCURO);
		return btn;
	}

	private void carregarPartidasDoUsuario() {
		partidasSoloUsuario = new ArrayList<>();
		partidasMultiUsuario = new ArrayList<>();

		if (usuarioLogado == null) {
			return;
		}

		int idAlvo = usuarioLogado.getId();
		String nomeAlvo = usuarioLogado.getNome();
		Central central = persistencia.carregarCentral();

		if (central.getPartidas() != null) {
			for (Partida p : central.getPartidas()) {
				if (p != null && !(p instanceof PartidaMultiplayer) && pertenceAoUsuario(p, idAlvo, nomeAlvo)) {
					partidasSoloUsuario.add(p);
				}
			}
		}

		if (central.getPartidasMultiplayer() != null) {
			for (PartidaMultiplayer pm : central.getPartidasMultiplayer()) {
				if (pm != null && pm.getIdsJogadores() != null && pm.getIdsJogadores().contains(idAlvo)) {
					partidasMultiUsuario.add(pm);
				}
			}
		}
	}

	private boolean pertenceAoUsuario(Partida p, int idAlvo, String nomeAlvo) {
		if (p.getUsuarioId() == idAlvo) {
			return true;
		}
		return nomeAlvo != null && p.getNomeUsuario() != null
				&& p.getNomeUsuario().equalsIgnoreCase(nomeAlvo);
	}

	private void aplicarFiltros(boolean alertarIdInvalido) {
		if (modeloTabela == null) {
			return;
		}

		modeloTabela.setRowCount(0);

		if (usuarioLogado == null) {
			if (lblResumo != null) {
				lblResumo.setText("Nenhum usuário logado.");
			}
			return;
		}

		Integer idFiltro = null;
		String textoId = txtBuscaId != null ? txtBuscaId.getText().trim() : "";
		if (!textoId.isEmpty()) {
			try {
				idFiltro = Integer.parseInt(textoId);
			} catch (NumberFormatException ex) {
				if (alertarIdInvalido) {
					JOptionPane.showMessageDialog(
							this,
							"Digite apenas um número válido para o ID da partida.",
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

		String modoSel = cbModo != null ? (String) cbModo.getSelectedItem() : "Todos";
		String resSel = cbResultado != null ? (String) cbResultado.getSelectedItem() : "Todos";

		int exibidas = 0;
		int idAlvo = usuarioLogado.getId();

		if ("Todos".equals(modoSel) || "Solo".equals(modoSel)) {
			for (Partida p : partidasSoloUsuario) {
				if (idFiltro != null && p.getId() != idFiltro) {
					continue;
				}

				Resultado res = p.getResultado();
				String resTexto = res != null ? res.name() : "-";
				if (!"Todos".equals(resSel) && !resSel.equalsIgnoreCase(resTexto)) {
					continue;
				}

				String pontuacao = p.getPontosJogador() + " vs " + p.getPontosBanca() + " (Banca)";
				String variacao = (p.getVariacaoFichas() >= 0 ? "+" : "") + p.getVariacaoFichas();
				String dataHora = p.getDataHora() != null ? p.getDataHora() : "";

				modeloTabela.addRow(new Object[] {
						p.getId(),
						"Solo",
						dataHora,
						p.getValorAposta(),
						pontuacao,
						resTexto,
						variacao
				});
				exibidas++;
			}
		}

		if ("Todos".equals(modoSel) || "Multiplayer".equals(modoSel)) {
			for (PartidaMultiplayer pm : partidasMultiUsuario) {
				if (idFiltro != null && pm.getId() != idFiltro) {
					continue;
				}

				String resTexto = resolverResultadoJogador(pm, idAlvo);
				if (!"Todos".equals(resSel) && !resSel.equalsIgnoreCase(resTexto)) {
					continue;
				}

				String placar = montarPlacarMultiplayer(pm);
				String dataHora = pm.getDataHora() != null ? pm.getDataHora() : "";

				modeloTabela.addRow(new Object[] {
						pm.getId(),
						"Multiplayer",
						dataHora,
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

	private String resolverResultadoJogador(PartidaMultiplayer pm, int idJogador) {
		List<Integer> vencedores = pm.getIdsVencedores();
		if (vencedores == null || vencedores.isEmpty()) {
			return "-";
		}
		if (vencedores.contains(idJogador)) {
			return pm.isEmpate() ? "EMPATE" : "VITORIA";
		}
		return "DERROTA";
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
}