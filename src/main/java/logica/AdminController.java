package logica;

import java.util.List;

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
		boolean modificado = false;
		List<Usuario>  usuarios = central.getUsuarios();
		
		for(Usuario usuario : usuarios) {
			if(usuario.getId() == idUsuario) {
				usuario.setAtivo(novoStatus);
				modificado = true;
				break;
			}
		}
		if(modificado) {
			persistencia.salvarCentral(central);
		}
		return false;
	}
	
	public boolean alterarStatusAdmin(int idUsuario, boolean novoStatusAdmin) {
		Central central = persistencia.carregarCentral();
		List<Usuario> usuarios = central.getUsuarios();
		boolean modificado = false;
		
		for (Usuario usuario : usuarios) {
			if(usuario.getId() == idUsuario) {
				usuario.setAdmin(novoStatusAdmin);
				modificado = true;
				break;
			}
		}
		if(modificado) {
		persistencia.salvarCentral(central);
	}
		return false;
	}
	

}
