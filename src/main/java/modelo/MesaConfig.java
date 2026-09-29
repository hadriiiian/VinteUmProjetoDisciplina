package modelo;

import java.util.Objects;

public class MesaConfig {
	
	private int id;
	private String nome;
	private int apostaMinima;
	private int apostaMaxima;
	private int numeroBaralhos;
	private int pontoMinimoCroupier; // Fácil (16), Médio(17) e Díficil (18) só exemplos, pode modificar
	private float multiplicador;
	
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getNome() {
		return nome;
	}
	public void setNome(String nome) {
		this.nome = nome;
	}
	public int getApostaMinima() {
		return apostaMinima;
	}
	public void setApostaMinima(int apostaMinima) {
		this.apostaMinima = apostaMinima;
	}
	public int getApostaMaxima() {
		return apostaMaxima;
	}
	public void setApostaMaxima(int apostaMaxima) {
		this.apostaMaxima = apostaMaxima;
	}
	public int getNumeroBaralhos() {
		return numeroBaralhos;
	}
	public void setNumeroBaralhos(int numeroBaralhos) {
		this.numeroBaralhos = numeroBaralhos;
	}
	public int getPontoMinimoCroupier() {
		return pontoMinimoCroupier;
	}
	public void setPontoMinimoCroupier(int pontoMinimoCroupier) {
		this.pontoMinimoCroupier = pontoMinimoCroupier;
	}
	public float getMultiplicador() {
		return multiplicador;
	}
	public void setMultiplicador(float multiplicador) {
		this.multiplicador = multiplicador;
	}
	
	public MesaConfig() {
	}
	
	public MesaConfig(int id, String nome, int apostaMinima, int apostaMaxima, int numeroBaralhos,
			int pontoMinimoCroupier, float multiplicador) {
		super();
		this.id = id;
		this.nome = nome;
		this.apostaMinima = apostaMinima;
		this.apostaMaxima = apostaMaxima;
		this.numeroBaralhos = numeroBaralhos;
		this.pontoMinimoCroupier = pontoMinimoCroupier;
		this.multiplicador = multiplicador;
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
		
		MesaConfig outroId = (MesaConfig) o;
		return id == outroId.getId();
	}
	
	public String toString() {
		return String.format("%s (Mesa #%d) | Apostas: %d-%d fichas | Baralhos: %d | Croupier Para: %d pts | Bónus Ranque: %.1fx",
				nome, id, apostaMinima, apostaMaxima, numeroBaralhos, pontoMinimoCroupier, multiplicador);
	}
	
}
