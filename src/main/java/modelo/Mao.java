package modelo;
 
public class Mao {
	private Carta[] baralho = new Carta[12];
	private int qtdCartas = 0;
 
	//getters
	public Carta[] getBaralho() {
		return baralho;
	}
 
	public int getQtdCartas() {
		return qtdCartas;
	}
 
	public Carta getCarta(int indice) {
		if (indice < 0 || indice >= qtdCartas)
			throw new IndexOutOfBoundsException("Carta inexistente: " + indice);
		return baralho[indice];
	}
	
	public void addCartas(Carta c) {
		if (qtdCartas >= baralho.length) {
			throw new IllegalStateException("Mão cheia");
		}
		
		baralho[qtdCartas++] = c;
	}
 
	public int totalDePontosAtual() {
		int qtdA = 0;
		int pontos = 0;
 
		for (Carta c : baralho) {
			if (c != null) {
				if (c.getNumeracao().equals("Ás"))
					qtdA++;
				else
					pontos += c.getValor();
			}
 
		}
 
		if (qtdA == 0)
			return pontos;
 
		int pontosA = pontos + (qtdA - 1);
		return pontosA <= 10 ? pontosA + 11 : pontosA + 1;
 
	}
 
	public String toString() {
		String retorno = "[";
 
		for (int i = 0; i < qtdCartas; i++) {
			retorno += baralho[i].toString();
 
			if (i < qtdCartas - 1)
				retorno += ", ";
		}
		retorno += String.format("] (%d pontos)", this.totalDePontosAtual());
		return retorno;
	}
}