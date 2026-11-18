package modelo;

import java.util.Objects;

public class Aviso {
	
	private int id;
	private String titulo;
	private String mensagem;
	private String dataEnvio;
	private String dataVisto;
	private String status;
	private Integer idJogadorDestino;
	
	public Aviso() {
	}
	
	public Aviso(int id, 
			String titulo, 
			String mensagem, 
			String dataEnvio, 
			String dataVisto, 
			String status,
			Integer idJogadorDestino) {
		super();
		this.id = id;
		this.titulo = titulo;
		this.mensagem = mensagem;
		this.dataEnvio = dataEnvio;
		this.dataVisto = dataVisto;
		this.status = (status != null) ? status : "ENVIADO";
		this.idJogadorDestino = idJogadorDestino;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getMensagem() {
		return mensagem;
	}

	public void setMensagem(String mensagem) {
		this.mensagem = mensagem;
	}

	public String getDataEnvio() {
		return dataEnvio;
	}

	public void setDataEnvio(String dataEnvio) {
		this.dataEnvio = dataEnvio;
	}


	public String getDataVisto() {
		return dataVisto;
	}


	public void setDataVisto(String dataVisto) {
		this.dataVisto = dataVisto;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Integer getIdJogadorDestino() {
		return idJogadorDestino;
	}

	public void setIdJogadorDestino(Integer idJogadorDestino) {
		this.idJogadorDestino = idJogadorDestino;
	}
	
	public boolean isParaTodos() {
		return idJogadorDestino == null;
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
		
		Aviso outroId = (Aviso) o;
		return id == outroId.getId();
	}
	
	public String toString() {
		String destino = isParaTodos() ? "Todos" : "Jogador " + idJogadorDestino;
		return String.format("[%s] %s | Destino: %s | Status: %s - %s", 
							dataEnvio, titulo, destino, status, mensagem);
	}
	
}
