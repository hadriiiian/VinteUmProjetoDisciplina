package logica;

import java.awt.Font;
import java.util.List;
import java.util.NoSuchElementException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import gui.Cores;
import modelo.Central;
import dados.Persistencia;
import modelo.Usuario;
import modelo.Aviso;


public class AdminController {

	private Persistencia persistencia;
	private Central centralSolo;
	private List<Usuario> rankingSolo;
	private DefaultTableModel mSolo;
	
	private Central centralMultiplayer;
	private List<Usuario> rankingMultiplayer;
	private DefaultTableModel mMultiplayer;
	
	public AdminController() {
		this.persistencia = new Persistencia();
	}
	
	public Object[] tabelaRankingSolo() {
	    mSolo = new DefaultTableModel();
	    String[] colunas = {"Classificação", "Nome", "Pontos Solo", "Vitórias", "Empates", "Derrotas", "Fichas"};
	    mSolo = new DefaultTableModel(colunas, 0) {
			public boolean isCellEditable (int linha, int coluna) {
				return false;
			}
		};
		
	    JTable t = new JTable(mSolo);
	    t.setBackground(Cores.VERMELHO_TABELA); // fundo das celulas
		t.setGridColor(Cores.VERMELHO_TABELA); // cor das linhas do grid
		t.setSelectionBackground(Cores.VERMELHO_SELECAO); // cor da selecao
		t.setForeground(Cores.VINHO_ESCURO); // cor da fonte
		t.getTableHeader().setBackground(Cores.VERMELHO_CLARO); //cor do cabeçalho
		t.getTableHeader().setForeground(Cores.VINHO_ESCURO); // cor das letras do cabeçalho
		t.setFont(new Font("Henny Penny", Font.PLAIN, 12));
		t.getTableHeader().setFont(new Font("Henny Penny", Font.PLAIN, 14));

		/*
		// tirar linhas brancas do look and feel
		TableCellRenderer base = t.getTableHeader().getDefaultRenderer();
		t.getTableHeader().setDefaultRenderer((table, value, isSelected, hasFocus, row, col) -> {
			JComponent c = (JComponent) base.getTableCellRendererComponent(
					table, value, isSelected, hasFocus, row, col);
			c.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Cores.VINHO_ESCURO));
			return c;
		});
		*/
		
		JScrollPane s = new JScrollPane(t);
		s.getViewport().setBackground(Cores.VERMELHO_CLARO); //cor do rolador
		s.setBackground(Cores.VERMELHO_ESCURO); // cor do fundo do scroll pane em si
		/*
		s.setBorder(BorderFactory.createEmptyBorder()); // tira a borda branca do look and feel
		// seta a nova cor do canto do look and feel
		JPanel canto = new JPanel();
		canto.setBackground(Cores.VERMELHO_TABELA);
		s.setCorner(JScrollPane.UPPER_RIGHT_CORNER, canto);
		*/
		
		carregarTabelaSolo();
		
		Object[] c = {mSolo, t, s};
		
		return c;
	}
	
	public void carregarTabelaSolo() {
		centralSolo = persistencia.carregarCentral();
		rankingSolo = centralSolo.getRankingSolo();
		if (mSolo == null) {
			return;
		}
		mSolo.setRowCount(0);
		int posicao = 1;          
		for (Usuario u : rankingSolo) {
			Object[] linha = {
					posicao + "º lugar",
					u.getNome(),
					centralSolo.calcularPontosSolo(u.getId()),
					centralSolo.contarVitoriasSolo(u.getId()),
					centralSolo.contarEmpatesSolo(u.getId()),
					centralSolo.contarDerrotasSolo(u.getId()),
					u.getFichas()
					};
			mSolo.addRow(linha);
			posicao++;
		}
	}
	
	public Object[] tabelaRankingMultiplayer() {
		mMultiplayer = new DefaultTableModel();
	    String[] colunas = {"Classificação", "Nome", "Pontos Multiplayer", "Vitórias", "Empates", "Derrotas", "Fichas"};
	    mMultiplayer = new DefaultTableModel(colunas, 0) {
			public boolean isCellEditable (int linha, int coluna) {
				return false;
			}
		};
		
	    JTable t = new JTable(mMultiplayer);
	    t.setBackground(Cores.VERMELHO_TABELA); // fundo das celulas
		t.setGridColor(Cores.VERMELHO_TABELA); // cor das linhas do grid
		t.setSelectionBackground(Cores.VERMELHO_SELECAO); // cor da selecao
		t.setForeground(Cores.VINHO_ESCURO); // cor da fonte
		t.getTableHeader().setBackground(Cores.VERMELHO_CLARO); //cor do cabeçalho
		t.getTableHeader().setForeground(Cores.VINHO_ESCURO); // cor das letras do cabeçalho
		t.setFont(new Font("Henny Penny", Font.PLAIN, 12));
		t.getTableHeader().setFont(new Font("Henny Penny", Font.PLAIN, 14));

		/*
		// tirar linhas brancas do look and feel
		TableCellRenderer base = t.getTableHeader().getDefaultRenderer();
		t.getTableHeader().setDefaultRenderer((table, value, isSelected, hasFocus, row, col) -> {
			JComponent c = (JComponent) base.getTableCellRendererComponent(
					table, value, isSelected, hasFocus, row, col);
			c.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Cores.VINHO_ESCURO));
			return c;
		});
		*/
		
		JScrollPane s = new JScrollPane(t);
		s.getViewport().setBackground(Cores.VERMELHO_CLARO); //cor do rolador
		s.setBackground(Cores.VERMELHO_ESCURO); // cor do fundo do scroll pane em si
		/*
		s.setBorder(BorderFactory.createEmptyBorder()); // tira a borda branca do look and feel
		// seta a nova cor do canto do look and feel
		JPanel canto = new JPanel();
		canto.setBackground(Cores.VERMELHO_TABELA);
		s.setCorner(JScrollPane.UPPER_RIGHT_CORNER, canto);
		*/
		
		carregarTabelaMultiplayer();
		
		Object[] c = {mMultiplayer, t, s};
		
		return c;
	}
	
	public void carregarTabelaMultiplayer() {
		centralMultiplayer = persistencia.carregarCentral();
		rankingMultiplayer = centralMultiplayer.getRankingCompetitivo();
		if (mMultiplayer == null) {
			return;
		}
		mMultiplayer.setRowCount(0);
		int posicao = 1;          
		for (Usuario u : rankingMultiplayer) {
			Object[] linha = {
					posicao + "º lugar",
					u.getNome(),
					centralMultiplayer.calcularPontosCompetitivos(u),
					u.getVitorias(),
					u.getEmpates(),
					u.getDerrotas(),
					u.getFichas()
					};
			mMultiplayer.addRow(linha);
			posicao++;
		}
	}
	
	public List<Usuario> listarUsuarios() {
		Central central = persistencia.carregarCentral();
		return central.getTodosJogadores();
	}
	
	public boolean alterarStatusAtivo (int idUsuario, boolean novoStatus) {
		Central central = persistencia.carregarCentral();
		List<Usuario>  usuarios = central.getUsuarios();
		
		for(Usuario usuario : usuarios) {
			if(usuario.getId() == idUsuario) {
				usuario.setAtivo(novoStatus);
				return persistencia.salvarCentral(central);			
			}
		}
		
		throw new NoSuchElementException("Usuário com  ID " 
				+ idUsuario + " não encontrado");
	}
	
	public boolean alterarStatusAdmin(int idUsuario, boolean novoStatusAdmin) {
		Central central = persistencia.carregarCentral();
		List<Usuario> usuarios = central.getUsuarios();
		
		
		for (Usuario usuario : usuarios) {
			if(usuario.getId() == idUsuario) {
				usuario.setAdmin(novoStatusAdmin);
				return persistencia.salvarCentral(central);
			}
		}
		throw new NoSuchElementException("Usuário com  ID " 
				+ idUsuario + " não encontrado");
	}

	public boolean atualizarDadosUsuario(int idUsuario, String novoNome, String novoEmail, String novaSenha) throws AuthException {
		Central central = persistencia.carregarCentral();
		Usuario alvo = central.buscarPorId(idUsuario);
		if (alvo == null) {
			throw new NoSuchElementException("Usuário com ID " + idUsuario + " não encontrado");
		}

		if (novoNome != null && !novoNome.isBlank()) {
			String nome = novoNome.trim();
			if (nome.length() < 3) {
				throw new AuthException("O nome deve ter pelo menos 3 caracteres.");
			}
			Usuario existente = central.buscarPorNome(nome);
			if (existente != null && existente.getId() != idUsuario) {
				throw new AuthException("Esse nome de usuário já está em uso.");
			}
			alvo.setNome(nome);
		}

		if (novoEmail != null && !novoEmail.isBlank()) {
			String mail = AuthService.normalizarEmail(novoEmail);
			if (!mail.contains("@") || !mail.contains(".")) {
				throw new AuthException("E-mail inválido.");
			}
			Usuario existente = central.buscarPorEmail(mail);
			if (existente != null && existente.getId() != idUsuario) {
				throw new AuthException("Esse e-mail já está cadastrado.");
			}
			alvo.setEmail(mail);
		}

		if (novaSenha != null && !novaSenha.isBlank()) {
			AuthService auth = AuthService.padrao();
			auth.validarSenha(novaSenha);
			alvo.setSenhaHash(auth.gerarHash(novaSenha));
		}

		return persistencia.salvarCentral(central);
	}
	
	public boolean enviarAviso(String titulo, String mensagem, Integer idDestino) {
		if (titulo == null || titulo.isBlank() || 
			mensagem == null || mensagem.isBlank()) {
			throw new IllegalArgumentException("Titulo e mensagem são obrigatórios");
		}
		
		Central central = persistencia.carregarCentral();
		
		if(idDestino != null && central.buscarPorId(idDestino) == null) {
			throw new NoSuchElementException("Usuário com ID " + idDestino + " não encontrado");
		}
		
		String dataEnvio = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
		Aviso aviso = new Aviso(central.getProximoIdAviso(), 
				titulo.trim(), 
				mensagem.trim(), 
				dataEnvio, 
				null, 
				"ENVIADO", 
				idDestino);
		
		central.adicionarAviso(aviso);
		return persistencia.salvarCentral(central);
				
	}

}
