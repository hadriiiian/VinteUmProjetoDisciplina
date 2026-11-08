package logica;

import modelo.Baralho;
import modelo.Mao;

public class Jogo1v1v1v1 {

	public static final int QTD_JOGADORES = 4;
	
	private Baralho b;
	private Mao[] maos;
	private boolean[] parou;
	private int vez;
	private boolean fim;
	
	public Mao getMao(int jogador) {
		return maos[jogador];
	}
	
	public int getVez() {
		return vez;
	}
	
	public boolean isFim() {
		return fim;
	}
	
	public void iniciar() {
		b = new Baralho();
		maos = new Mao[QTD_JOGADORES];
		parou = new boolean[QTD_JOGADORES];
		fim = false;
		
		for (int i = 0; i < QTD_JOGADORES; i++) {
			maos[i] = new Mao();
		}
		
		// duas cartas para cada jgd
		for(int rodada = 0; rodada < 2; rodada++) {
			for(int i = 0; i < QTD_JOGADORES; i++) {
				maos[i].addCartas(b.puxarCarta());
			}
		}
		
		// quem fez 21 nao joga
		for(int i = 0; i < QTD_JOGADORES; i++) {
			parou[i] = maos[i].totalDePontosAtual() >= 21;
		}
		
		
		vez = QTD_JOGADORES - 1;
		avancar();
	}
	
	public boolean compra(int jogador) {
		if (fim || jogador != vez) 
			return false;
			
			maos[jogador].addCartas(b.puxarCarta());
			
			if (maos[jogador].totalDePontosAtual() >= 21) {
				parou[jogador] = true;
				avancar();
		}
			
			return true;
			
	}
	
	public boolean ficar (int jogador) {
		if(fim || jogador != vez)
			return false;
		
		parou[jogador] = true;
		avancar();
		return true;
	}
	
	private void avancar() {
		for (int k = 1; k <= QTD_JOGADORES; k++) {
			int proximo = (vez + k) % QTD_JOGADORES;
			if (!parou[proximo]) {
				vez = proximo;
				return;
			}
		}
		fim = true;
	}
	
	private int melhorPontuação() {
		int melhor = -1;
		for(int i = 0; i < QTD_JOGADORES; i++) {
			int pontos = maos[i].totalDePontosAtual();
			if(pontos <= 21 && pontos > melhor) {
				melhor = pontos;
			}
		}
		return melhor;
	}
	
	public String  resultado(int jogador) {
		int melhor = melhorPontuação();
		
		if (melhor == -1) 
			return "Empate";
		
		if (maos[jogador].totalDePontosAtual() != melhor) 
			return "Você Perdeu!";
		
		for (int i = 0; i < QTD_JOGADORES; i++) {
			if(i != jogador && maos[i].totalDePontosAtual() == melhor)
				return "Empate";
		}
		return "Você Ganhou!";
	}
	
}
