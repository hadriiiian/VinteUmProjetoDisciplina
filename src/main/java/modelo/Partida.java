package modelo;

import java.util.Objects;

public class Partida {
	
	private int id;
	private int usuarioId;
	private String nomeUsuario;
	private String dataHora;
	private int valorAposta;
	private int pontosJogador;
	private int pontosBanca;
	private Resultado resultado;
	private int variacaoFichas;
	
	public int getId() {
		return id;
	}
	
	public void setId(int id) {
		this.id = id;
	}
	
	public int getUsuarioId() {
		return usuarioId;
	}
	
	public void setUsuarioId(int id) {
		this.usuarioId = id;
	}
	
	public String getNomeUsuario() {
		return nomeUsuario;
	}
	
	public void setNomeUsuario(String nomeUsuario) {
		this.nomeUsuario = nomeUsuario;
	}
	
	public String getDataHora() {
		return dataHora;
	}
	
	public void setDataHora(String dataHora) {
		this.dataHora = dataHora;
	}
	
	public int getValorAposta() {
		return valorAposta;
	}
	
	public void setValorAposta(int valorAposta) {
		this.valorAposta = valorAposta;
	}

	public int getPontosJogador() {
		return pontosJogador;
	}

	public void setPontosJogador(int pontosJogador) {
		this.pontosJogador = pontosJogador;
	}

	public int getPontosBanca() {
		return pontosBanca;
	}

	public void setPontosBanca(int pontosBnaca) {
		this.pontosBanca = pontosBnaca;
	}

	public Resultado getResultado() {
		return resultado;
	}

	public void setResultado(Resultado resultado) {
		this.resultado = resultado;
	}

	public int getVariacaoFichas() {
		return variacaoFichas;
	}

	public void setVariacaoFichas(int variacaoFichas) {
		this.variacaoFichas = variacaoFichas;
	}

	public Partida() {
	}

	public Partida(int id, int usuarioId, String nomeUsuario, String dataHora, int valorAposta, int pontosJogador,
			int pontosBanca, Resultado resultado, int variacaoFichas) {
		super();
		this.id = id;
		this.usuarioId = usuarioId;
		this.nomeUsuario = nomeUsuario;
		this.dataHora = dataHora;
		this.valorAposta = valorAposta;
		this.pontosJogador = pontosJogador;
		this.pontosBanca = pontosBanca;
		this.resultado = resultado;
		this.variacaoFichas = variacaoFichas;
	}
	
	public int hashCode() {
		return Objects.hash(id);
	}

	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null)
			return false;
		if (getClass() != o.getClass())
			return false;
		
		Partida outro = (Partida) o;
		return id == outro.getId();
	}

	public String toString() {
		return String.format("[%s] %s | Aposta: %d | Jogador (%d pts) vs Banca (%d pts) | Res: %s (%+d)",
				dataHora, nomeUsuario, valorAposta, pontosJogador, pontosBanca, resultado, variacaoFichas);
	}
	
	
	
}
