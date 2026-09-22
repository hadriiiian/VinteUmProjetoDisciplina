package br.com.vinteum.dados;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import br.com.vinteum.modelo.Conquista;

public class ConquistaDAO {
	
	public List<Conquista> listarTodas() {
		return Arrays.asList(Conquista.values());
	}
	
	public boolean desbloquearConquista(int idJogador, Conquista conquista) {
		String sql = """
				INSERT OR IGNORE INTO jogadores_conquistas (id_jogadores, id_conquistas)
				VALUES (?, (SELECT id_conquistas FROM conquistas WHERE chave_condicao = ?))
				""";
		
		try (Connection conn = Conexao.conectar();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
				
				stmt.setInt(1, idJogador);
				stmt.setString(2,  conquista.name());
				
				int linhasAfetadas = stmt.executeUpdate();
				if(linhasAfetadas > 0) {
					System.out.println("Conquista desbloqueada: " + conquista.getNome());
					return true;
				}
		} catch (SQLException e) {
			System.err.println("Erro ao desbloquear conquista: " + e.getMessage());
		}
		
		return false;
	}
	
	public List<Conquista> buscarPorJogador(int idJogador){
		List<Conquista> conquistas = new ArrayList<>();
		String sql = """
				SELECT c.chave_condicao FROM conquistas c
				INNER JOIN jogadores_conquistas jc ON c.id_conquistas = jc.id_conquistas
				WHERE jc.id_jogadores = ?
				""";
		
		try (Connection conn = Conexao.conectar();
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			
			stmt.setInt(1,  idJogador);
			
			try (ResultSet rs = stmt.executeQuery()) {
				while(rs.next()) {
					String chave = rs.getString("chave_condicao");
					conquistas.add(Conquista.valueOf(chave));
				}
			}
			
		} catch (SQLException e) {
			System.err.println("Erro ao buscar conquistas do jogador: " + e.getMessage());
		} catch(IllegalArgumentException e) {
			System.err.println("Chave de conquista não encontrada no Enum: " + e.getMessage());
		}
		
		return conquistas;
	}
	
}
