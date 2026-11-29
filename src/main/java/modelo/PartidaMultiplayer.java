package modelo;

import java.util.ArrayList;
import java.util.List;

public class PartidaMultiplayer extends Partida {

	private List<Integer> idsJogadores = new ArrayList<>();
	private List<String> nomesJogadores = new ArrayList<>();
	private List<Integer> pontuacoes = new ArrayList<>();
	private List<Integer> idsVencedores = new ArrayList<>();
	private String codigoSincronizacao;

	public PartidaMultiplayer() {
		super();
	}

	public PartidaMultiplayer(int id, String dataHora, int valorAposta, List<Usuario> jogadores) {
		super(id, 0, "Multiplayer", dataHora, valorAposta, 0, 0, null, 0);
		if (jogadores != null) {
			for (Usuario u : jogadores) {
				if (u != null) {
					idsJogadores.add(u.getId());
					nomesJogadores.add(u.getNome());
					pontuacoes.add(0);
				}
			}
		}
	}

	public List<Integer> getIdsJogadores() {
		return idsJogadores;
	}

	public void setIdsJogadores(List<Integer> idsJogadores) {
		this.idsJogadores = idsJogadores;
	}

	public List<String> getNomesJogadores() {
		return nomesJogadores;
	}

	public void setNomesJogadores(List<String> nomesJogadores) {
		this.nomesJogadores = nomesJogadores;
	}

	public List<Integer> getPontuacoes() {
		return pontuacoes;
	}

	public void setPontuacoes(List<Integer> pontuacoes) {
		this.pontuacoes = pontuacoes;
	}

	public List<Integer> getIdsVencedores() {
		return idsVencedores;
	}

	public void setIdsVencedores(List<Integer> idsVencedores) {
		this.idsVencedores = idsVencedores;
	}

	public String getCodigoSincronizacao() {
		return codigoSincronizacao;
	}

	public void setCodigoSincronizacao(String codigoSincronizacao) {
		this.codigoSincronizacao = codigoSincronizacao;
	}

	public int getQuantidadeJogadores() {
		return idsJogadores.size();
	}

	public void registrarPontuacao(int usuarioId, int pontos) {
		int indice = idsJogadores.indexOf(usuarioId);
		if (indice != -1 && indice < pontuacoes.size()) {
			pontuacoes.set(indice, pontos);
		}
	}

	public int getPontuacaoJogador(int usuarioId) {
		int indice = idsJogadores.indexOf(usuarioId);
		if (indice != -1 && indice < pontuacoes.size()) {
			return pontuacoes.get(indice);
		}
		return 0;
	}

	public void adicionarVencedor(int usuarioId) {
		if (!idsVencedores.contains(usuarioId)) {
			idsVencedores.add(usuarioId);
		}
	}

	public boolean isEmpate() {
		return idsVencedores.size() > 1;
	}

	
	public String toString() {
		String placar = "";
		for (int i = 0; i < idsJogadores.size(); i++) {
			if (i > 0) {
				placar += " | ";
			}
			placar += "ID " + idsJogadores.get(i) + ": " + pontuacoes.get(i) + " pts";
		}

		String resumo;
		if (idsVencedores.isEmpty()) {
			resumo = "Sem vencedor";
		} else if (isEmpate()) {
			resumo = "Empate (" + idsVencedores + ")";
		} else {
			resumo = "Vencedor ID " + idsVencedores.get(0);
		}

		return String.format("[%s] %d jogadores | Aposta: %d | %s | %s",
				getDataHora(), getQuantidadeJogadores(), getValorAposta(), placar, resumo);
	}
}