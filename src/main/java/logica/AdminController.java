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
	
	public String textoDoRanking() {
	    Central central = persistencia.carregarCentral();
	    List<Usuario> ranking = central.getRankingCompetitivo();

	    if (ranking.isEmpty()) {
	        return "Nenhum jogador cadastrado.";
	    }

	    String texto = "";
	    int posicao = 1;

	    for (Usuario u : ranking) {
	        texto += String.format("%dº  %s  -  %d pts  (%dV %dE %dD)  -  %d fichas\n",
	                posicao, u.getNome(), central.calcularPontosCompetitivos(u),
	                u.getVitorias(), u.getEmpates(), u.getDerrotas(), u.getFichas());
	        posicao++;
	    }
	    return texto;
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
