package br.com.vinteum.dados;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import br.com.vinteum.modelo.Usuario;

public class UsuarioDAO {
	
	public boolean cadastrar (Usuario usuario) {
		String sql = "INSERT INTO jogadores (nome, senha) VALUES (?, ?)";
		
		try (Connection conn = Conexao.conectar();
				PreparedStatement stmt = conn.prepareStatement(sql)){
					stmt.setString(1, usuario.getNome());
					stmt.setString(2, usuario.getSenhaHash());
					
					stmt.executeUpdate();
					System.out.println("Jogador Cadastrado!");
					return true;
				} catch(SQLException e) {
					System.err.println("Erro ao cadastrar jogador: " + e.getMessage());
					return false;
				}
	}
	
}
