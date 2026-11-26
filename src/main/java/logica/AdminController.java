package logica;

import java.awt.Color;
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

import modelo.Central;
import dados.Persistencia;
import modelo.Usuario;
import modelo.Aviso;


public class AdminController {

	private Persistencia persistencia;
	private Central central;
	private List<Usuario> ranking;
	private DefaultTableModel m;
	
	public AdminController() {
		this.persistencia = new Persistencia();
	}
	
	public Object[] tabelaRankingSolo() {
	    m = new DefaultTableModel();
	    String[] colunas = {"Classificação", "Nome", "Pontos Solo", "Vitórias", "Empates", "Derrotas", "Fichas"};
	    m = new DefaultTableModel(colunas, 0) {
			public boolean isCellEditable (int linha, int coluna) {
				return false;
			}
		};
		
	    JTable t = new JTable(m);
	    t.setBackground(new Color(0xF6174D)); // fundo das celulas
		t.setGridColor(new Color(0xF6174D)); // cor das linhas do grid
		t.setSelectionBackground(new Color(0xf83a66)); // cor da selecao
		t.setForeground(new Color(0x450717)); // cor da fonte
		t.getTableHeader().setBackground(new Color(0xdd083d)); //cor do cabeçalho
		t.getTableHeader().setForeground(new Color(0x450717)); // cor das letras do cabeçalho
		t.setFont(new Font("Henny Penny", Font.PLAIN, 12));
		t.getTableHeader().setFont(new Font("Henny Penny", Font.PLAIN, 14));

		// tirar linhas brancas do look and feel
		TableCellRenderer base = t.getTableHeader().getDefaultRenderer();
		t.getTableHeader().setDefaultRenderer((table, value, isSelected, hasFocus, row, col) -> {
			JComponent c = (JComponent) base.getTableCellRendererComponent(
					table, value, isSelected, hasFocus, row, col);
			c.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x450717)));
			return c;
		});
		
		JScrollPane s = new JScrollPane(t);
		s.getViewport().setBackground(new Color(0xdd083d)); //cor do rolador
		s.setBackground(new Color(0xB5133A)); // cor do fundo do scroll pane em si
		s.setBorder(BorderFactory.createEmptyBorder()); // tira a borda branca do look and feel
		// seta a nova cor do canto do look and feel
		JPanel canto = new JPanel();
		canto.setBackground(new Color(0xF6174D));
		s.setCorner(JScrollPane.UPPER_RIGHT_CORNER, canto);
		
		carregarTabelaSolo();
		
		Object[] c = {m, t, s};
		
		return c;
	}
	
	public void carregarTabelaSolo() {
		central = persistencia.carregarCentral();
		ranking = central.getRankingCompetitivo();
		if (m == null) {
			return;
		}
		m.setRowCount(0);
		int posicao = 1;          
		for (Usuario u : ranking) {
			Object[] linha = {
					posicao + "º lugar",
					u.getNome(),
					central.calcularPontosCompetitivos(u),
					u.getVitorias(),
					u.getEmpates(),
					u.getDerrotas(),
					u.getFichas()
					};
			m.addRow(linha);
			posicao++;
		}
	}
	
	public Object[] tabelaRankingMultiplayer() {
	    m = new DefaultTableModel();
	    String[] colunas = {"Classificação", "Nome", "Pontos Solo", "Vitórias", "Empates", "Derrotas", "Fichas"};
	    m = new DefaultTableModel(colunas, 0) {
			public boolean isCellEditable (int linha, int coluna) {
				return false;
			}
		};
		
	    JTable t = new JTable(m);
	    t.setBackground(new Color(0xF6174D)); // fundo das celulas
		t.setGridColor(new Color(0xF6174D)); // cor das linhas do grid
		t.setSelectionBackground(new Color(0xf83a66)); // cor da selecao
		t.setForeground(new Color(0x450717)); // cor da fonte
		t.getTableHeader().setBackground(new Color(0xdd083d)); //cor do cabeçalho
		t.getTableHeader().setForeground(new Color(0x450717)); // cor das letras do cabeçalho
		t.setFont(new Font("Henny Penny", Font.PLAIN, 12));
		t.getTableHeader().setFont(new Font("Henny Penny", Font.PLAIN, 14));

		// tirar linhas brancas do look and feel
		TableCellRenderer base = t.getTableHeader().getDefaultRenderer();
		t.getTableHeader().setDefaultRenderer((table, value, isSelected, hasFocus, row, col) -> {
			JComponent c = (JComponent) base.getTableCellRendererComponent(
					table, value, isSelected, hasFocus, row, col);
			c.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x450717)));
			return c;
		});
		
		JScrollPane s = new JScrollPane(t);
		s.getViewport().setBackground(new Color(0xdd083d)); //cor do rolador
		s.setBackground(new Color(0xB5133A)); // cor do fundo do scroll pane em si
		s.setBorder(BorderFactory.createEmptyBorder()); // tira a borda branca do look and feel
		// seta a nova cor do canto do look and feel
		JPanel canto = new JPanel();
		canto.setBackground(new Color(0xF6174D));
		s.setCorner(JScrollPane.UPPER_RIGHT_CORNER, canto);
		
		carregarTabelaSolo();
		
		Object[] c = {m, t, s};
		
		return c;
	}
	
	public List<Usuario> listarUsuarios() {
		Central central = persistencia.carregarCentral();
		return central.getUsuarios();
	}
	
	public boolean alterarStatusAtivo (int idUsuario, boolean novoStatus) {
		Central central = persistencia.carregarCentral();
		List<Usuario>  usuarios = central.getUsuarios();
		
		for(Usuario usuario : usuarios) {
			if(usuario.getId() == idUsuario) {
				usuario.setAtivo(novoStatus);
				return persistencia.salvarCentral(central);			}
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
