package modelo;

import java.util.Objects;

public class Usuario {
	private int id;
	private String nome;
	private String email;
	private int vitorias;
	private int derrotas;
	private int empates;
	private int fichas;
	private String dataCadastro;
	private String senhaHash;
	
	private boolean admin;
	private boolean ativo;
	
	//construtor
	public Usuario() {
		this.ativo = true;
		this.admin = false;
	}
	public Usuario(int id, 
			String nome, 
			int vitorias, 
			int derrotas, 
			int empates, 
			int fichas, 
			String dataCadastro, 
			String senhaHash) 
	{
		this(id, nome, null, vitorias, derrotas, empates, 
				fichas, dataCadastro, senhaHash);
	}
	public Usuario(int id, String nome, String email, int vitorias, int derrotas, int empates, int fichas, String dataCadastro, String senhaHash) {
		super();
		this.id = id;
		this.nome = nome;
		this.email = email;
		this.vitorias = vitorias;
		this.derrotas = derrotas;
		this.empates = empates;
		this.fichas = fichas;
		this.dataCadastro = dataCadastro;
		this.senhaHash = senhaHash;
		
		
		this.ativo = true;
		this.admin = false;
	}
	
	//getters
	public int getId() {
		return id;
	}
	public String getNome() {
		return nome;
	}
	public String getEmail() {
		return email;
	}
	public int getVitorias() {
		return vitorias;
	}
	public int getDerrotas() {
		return derrotas;
	}
	public int getEmpates() {
		return empates;
	}
	public int getFichas() {
		return fichas;
	}
	public String getDataCadastro() {
		return dataCadastro;
	}
	public String getSenhaHash() {
		return senhaHash;
	}
	public boolean isAdmin() {
		return admin;
	}
	public boolean isAtivo() {
		return ativo;
	}
	
	//setters
	public void setEmail(String email) {
		this.email = email;
	}
	public void setNome(String nome) {
		this.nome = nome;
	}
	public void setAdmin(boolean admin) {
		this.admin = admin;
	}
	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}
	public void setSenhaHash(String senhaHash) {
		this.senhaHash = senhaHash;
	}
	
	public void adicionarFichas(int quantidade) {
		if (quantidade > 0) {
			this.fichas += quantidade;
		}
	}
	
	public boolean removerFichas(int quantidade) {
		if (quantidade > 0 && temFichas(quantidade)) {
			this.fichas -= quantidade;
			return true;
		}
		return false;
	}
	
	public boolean temFichas(int quantidade) {
		return this.fichas >= quantidade;
	}
	
	
	
	public boolean equals(Object o) {
		if (this == o) { return true;}
		if(o == null || getClass() != o.getClass()) {return false;}
		
		Usuario outroUsuario = (Usuario) o;
		
		return this.id == outroUsuario.getId();
	}
	
	public void registrar(Resultado r) {
		if (r == null) {
			return;
		}
		switch(r) {
		case VITORIA -> vitorias++;
		case EMPATE -> empates++;
		case DERROTA -> derrotas++;
		}
	}
	
	public int hashCode() {
		return Objects.hash(id);
	}
	
	public String toString() {
		return String.format("%s [%dV; %dE, %dD]", nome, vitorias, empates, derrotas);
	}
}
