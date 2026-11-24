package logica;

import java.util.List;
import java.util.NoSuchElementException;

import modelo.Central;
import dados.Persistencia;
import modelo.Usuario;


public class AdminController {

	private Persistencia persistencia;
	
	public AdminController() {
		this.persistencia = new Persistencia();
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
	

}
