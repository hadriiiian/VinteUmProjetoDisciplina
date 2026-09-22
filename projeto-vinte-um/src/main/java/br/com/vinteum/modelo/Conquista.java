package br.com.vinteum.modelo;

public enum Conquista {
	PRIMEIRA_VITORIA("Primeira Vitória!", "Vencer sua Primeira Partida."), 
	BLACKJACK_NATURAL("BlackJack Natural", "Conseguir 21 pontos com 2 cartas."), 
	CINCO_CARTAS("Mão Cheia", "Acumular 5 cartas na mão sem estourar 21 pontos."), 
	APOSTA_ALTA("High Roller", "Aposta 500 ou mais fichas numa única rodada."), 
	PONTOS_EXATOS_21("No Limite", "Atingir 21 pontos após pedir uma ou mais cartas"), 
	SALDO_1000("Rei das Fichas", "Alcançar um saldo de 1000 fichas ou mais.");

	private final String nome;
	private final String descricao;
	
	Conquista(String n, String d){
		this.nome = n;
		this.descricao = d;
	}

	public String getNome() {
		return nome;
	}

	public String getDescricao() {
		return descricao;
	}
	
	public String toString() {
		return String.format("%s - %s", nome, descricao);
	}
}
