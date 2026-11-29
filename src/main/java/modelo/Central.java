package modelo;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class Central {
	
	private List<Partida> partidas = new ArrayList<>();
	private List<Usuario> usuarios = new ArrayList<>();
	private List<Aviso> avisos = new ArrayList<>();
	private List<PartidaMultiplayer> partidasMultiplayer = new ArrayList<>();
	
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
	public List<PartidaMultiplayer> getPartidasMultiplayer() {
		return partidasMultiplayer;
	}
	public void setPartidasMultiplayer(List<PartidaMultiplayer> partidasMultiplayer) {
		this.partidasMultiplayer = partidasMultiplayer;
	}

	public void adicionarPartidaMultiplayer(PartidaMultiplayer partida) {
		if (partida != null && !partidasMultiplayer.contains(partida)) {
			partidasMultiplayer.add(partida);
		}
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
			if (u != null && u.getId() == id) {
				return u;
			}
		} 
		return null;
	}
	
	//usado para cadastro de login do usuario
	public Usuario buscarPorNome(String nome) {
		for (Usuario u : usuarios) {
			if (u.getNome() != null && u.getNome().equalsIgnoreCase(nome)) {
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
			if (p != null && p.getUsuarioId() == usuarioId) {
				resultado.add(p);
			}
		}
		return resultado;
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
			if (a != null && (a.isParaTodos() 
				|| (a.getIdJogadorDestino() != null 
				&& a.getIdJogadorDestino() == usuarioId))) {
				
				resultado.add(a);
			}
		}
		return resultado;
	} 
	
	public int getProximoIdUsuario() {
		int maxId = 0;
		for (Usuario u : usuarios) {
			if (u != null && u.getId() > maxId) {
				maxId = u.getId();
			}
		}
		return maxId + 1;
	}
	
	public int getProximoIdPartida() {
		int maxId = 0;
		for (Partida p : partidas) {
			if (p != null && p.getId() > maxId) {
				maxId = p.getId();
			}
		}
		return maxId + 1;
	}
	
	public int getProximoIdAviso() {
	    int maxId = 0;
	    for (Aviso a : avisos) {
	        if (a != null && a.getId() > maxId) {
	            maxId = a.getId();
	        }
	    }
	    return maxId + 1;
	}
	
	public int getProximoIdPartidaMultiplayer() {
		int maxId = 0;
		for (PartidaMultiplayer p : partidasMultiplayer) {
			if (p != null && p.getId() > maxId) {
				maxId = p.getId();
			}
		}
		return maxId + 1;
	}
	
	public List<Usuario> getTodosJogadores() {
	       List<Usuario> lista = new ArrayList<>();
	       if (usuarios != null) {
	           for (Usuario u : usuarios) {
	               if (u != null && !u.isAdmin()) {
	                   lista.add(u);
	               }
	           }
	       }
       return lista;
	}
	
	public int getPosicaoRankingSolo(Usuario u) {
        if (u == null) return -1;
        List<Usuario> r = getRankingSolo();
        for (int i = 0; i < r.size(); i++) {
            if (r.get(i).getId() == u.getId()) {
                return i + 1;
            }
        }
        return -1;
    }

	public int getPosicaoRankingCompetitivo(Usuario u) {
        if (u == null) return -1;
        List<Usuario> r = getRankingCompetitivo();
        for (int i = 0; i < r.size(); i++) {
            if (r.get(i).getId() == u.getId()) {
                return i + 1;
            }
        }
        return -1;
    }
	
	public int calcularPontosCompetitivos(Usuario u) {
		if(u == null) {
			return 0;
		}
		return (u.getVitorias() * 3) + (u.getEmpates() * 1);
	}
	
	public List<Usuario> getRankingCompetitivo() {
		if (usuarios == null) {
			return new ArrayList<>();
		}
		return usuarios.stream()
				.filter(u -> u != null && !u.isAdmin())
				.sorted((a, b) -> {
		            int pontosA = calcularPontosCompetitivos(a);
		            int pontosB = calcularPontosCompetitivos(b);
		            if (pontosA != pontosB) {
		                return Integer.compare(pontosB, pontosA);
		            }
		            if (a.getVitorias() != b.getVitorias()) {
		                return Integer.compare(b.getVitorias(), a.getVitorias());
		            }
		            return Integer.compare(b.getFichas(), a.getFichas());
		        })
		        .collect(Collectors.toList());
			
	}
	
	public int calcularPontosSolo(int usuarioId) {
		if(partidas == null) {
			return 0;
		}
		 return (contarVitoriasSolo(usuarioId) * 3) + contarEmpatesSolo(usuarioId);
	}
	
	public List<Usuario> getRankingSolo() {
		if(usuarios == null) {
			return new ArrayList<>();
		}
		return usuarios.stream()
	            .filter(u -> u != null && !u.isAdmin())
	            .sorted((a, b) -> {
	                int pontosA = calcularPontosSolo(a.getId());
	                int pontosB = calcularPontosSolo(b.getId());
	                if (pontosA != pontosB) {
	                    return Integer.compare(pontosB, pontosA);
	                }
	                int vitA = contarVitoriasSolo(a.getId());
	                int vitB = contarVitoriasSolo(b.getId());
	                if (vitA != vitB) {
	                    return Integer.compare(vitB, vitA);
	                }
	                return Integer.compare(b.getFichas(), a.getFichas());
	            })
	            .collect(Collectors.toList());
	}
	
	public int contarVitoriasSolo(int usuarioId) {
	    if (partidas == null) {
	        return 0;
	    }
	    return (int) partidas.stream()
	            .filter(p -> p != null && p.getUsuarioId() == usuarioId)
	            .filter(p -> p.getResultado() == Resultado.VITORIA)
	            .count();
	}

	public int contarEmpatesSolo(int usuarioId) {
	    if (partidas == null) {
	        return 0;
	    }
	    return (int) partidas.stream()
	            .filter(p -> p != null && p.getUsuarioId() == usuarioId)
	            .filter(p -> p.getResultado() == Resultado.EMPATE)
	            .count();
	}

	public int contarDerrotasSolo(int usuarioId) {
	    if (partidas == null) {
	        return 0;
	    }
	    return (int) partidas.stream()
	            .filter(p -> p != null && p.getUsuarioId() == usuarioId)
	            .filter(p -> p.getResultado() == Resultado.DERROTA)
	            .count();
	}
	
}
