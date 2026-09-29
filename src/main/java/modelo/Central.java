package modelo;
import java.util.List;
import java.util.ArrayList;

public class Central {
	
	private List<Partida> partidas = new ArrayList<>();
	private List<Usuario> usuarios = new ArrayList<>();
	private List<Aviso> avisos = new ArrayList<>();
	private List<MesaConfig> mesas = new ArrayList<>();
	
	public Central() {
	}
	
	public List<Usuario> getUsuarios(){
		return usuarios;
	}
	
	public void setUsuarios(List<Usuario> usuarios) {
		this.usuarios = usuarios;
	}

	public List<Partida> getPartidas() {
		return partidas;
	}

	public void setPartidas(List<Partida> partidas) {
		this.partidas = partidas;
	}

	public List<Aviso> getAvisos() {
		return avisos;
	}

	public void setAvisos(List<Aviso> avisos) {
		this.avisos = avisos;
	}

	public List<MesaConfig> getMesas() {
		return mesas;
	}

	public void setMesas(List<MesaConfig> mesas) {
		this.mesas = mesas;
	}

	public void adicionarUsuario(Usuario usuario) {
		if (usuario != null && !usuarios.contains(usuario)) {
			usuarios.add(usuario);
		}
	}
	
	public boolean removerUsuario(Usuario usuario) {
		if(usuario != null && usuarios.contains(usuario)) {
			usuarios.remove(usuario);
			return true;
		}
		return false;
	}
	
	//usado para a autenticação na recuperação de senha
	public Usuario buscarPorEmail(String email) {
		for(Usuario u : usuarios) {
			if(u.getEmail() != null && u.getEmail().equalsIgnoreCase(email)) {
				return u;
			}
		}
		return null;
	}
	
	//usado para as estatisticas (partida, aviso, fichas) do jogador
	public Usuario buscarPorId(int id) {
		for(Usuario u : usuarios) {
			if (u.getId() == id) {
				return u;
			}
		} 
		return null;
	}
	
	//usado para cadastro de login do usuario
	public Usuario buscarPorNome(String nome) {
		for (Usuario u : usuarios) {
			if (u.getNome().equalsIgnoreCase(nome)) {
				return u;
			}
		}
		return null;
	}
	
	public void adicionarPartida(Partida partida) {
		if(partida != null && !partidas.contains(partida)) {
			partidas.add(partida);
		}
	}
	
	public List<Partida> buscarPartidaPorJogador (int usuarioId) {
		List<Partida> resultado = new ArrayList<>();
		for(Partida p : partidas) {
			if (p.getUsuarioId() == usuarioId) {
				resultado.add(p);
			}
		}
		return resultado;
	}
	
	public void adicionarMesa(MesaConfig mesa) {
		if (mesa != null && !mesas.contains(mesa)) {
			mesas.add(mesa);
		}
	}
	
	public MesaConfig buscarMesaId(int idMesa) {
		for(MesaConfig m : mesas) {
			if(m.getId() == idMesa) {
				return m;
			}
		}
		return null;
	}
	
	public void adicionarAviso(Aviso aviso) {
		if (aviso != null && !avisos.contains(aviso)) {
			avisos.add(aviso);
		}
	}
	
	public boolean removerAviso(Aviso aviso) {
		if (aviso != null && avisos.contains(aviso)) {
			return avisos.remove(aviso);
		}
		return false;
	}
	
	public List<Aviso> buscarAvisoPorJogador (int usuarioId) { 
		List<Aviso> resultado = new ArrayList<>();
		for (Aviso a : avisos) {
			if (a.getIdJogadorDestino() == usuarioId || a.isParaTodos()) {
				resultado.add(a);
			}
		}
		return resultado;
	}
	
	public int getProximoIdUsuario() {
		int maxId = 0;
		for (Usuario u : usuarios) {
			if (u.getId() > maxId) {
				maxId = u.getId();
			}
		}
		return maxId + 1;
	}
	
	public int getProximoIdPartida() {
		int maxId = 0;
		for (Partida p : partidas) {
			if (p.getId() > maxId) {
				maxId = p.getId();
			}
		}
		return maxId + 1;
	}
	
}
