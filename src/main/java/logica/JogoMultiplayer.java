package logica;

import modelo.Baralho;
import modelo.Mao;

public class JogoMultiplayer {

	public static final int QTD_PADRAO_JOGADORES = 4;
	
	private final int qtdJogadores;
	private Baralho b;
	private Mao[] maos;
	private boolean[] parou;
	private int vez;
	private boolean fim;
	
	public JogoMultiplayer() {
		this(QTD_PADRAO_JOGADORES);
	}
	
	public JogoMultiplayer(int qtdJogadores) {
		if (qtdJogadores < 2) {
			throw new IllegalArgumentException("precisa de pelo menos 2 jogadores");
		}
		this.qtdJogadores = qtdJogadores;
	}
	
	public int getQtdJogadores() {
		return qtdJogadores;
	}
	
	public Mao getMao(int jogador) {
		return maos[jogador];
	}
	
	public int getVez() {
		return vez;
	}
	
	public boolean isFim() {
		return fim;
	}

	public boolean isParou(int jogador) {
		return parou != null && jogador >= 0 && jogador < parou.length && parou[jogador];
	}
	
	public void iniciar() {
		b = new Baralho();
		maos = new Mao[qtdJogadores];
		parou = new boolean[qtdJogadores];
		fim = false;
		
		for (int i = 0; i < qtdJogadores; i++) {
			maos[i] = new Mao();
		}
		
		// distribui 2 cartas na mao de cada um
		for (int rodada = 0; rodada < 2; rodada++) {
			for (int i = 0; i < qtdJogadores; i++) {
				maos[i].addCartas(b.puxarCarta());
			}
		}
		
		// bateu 21 de cara ja encerra o turno dele
		for (int i = 0; i < qtdJogadores; i++) {
			parou[i] = maos[i].totalDePontosAtual() >= 21;
		}
		
		vez = qtdJogadores - 1;
		avancar();
	}
	
	public boolean compra(int jogador) {
		if (fim || jogador != vez) {
			return false;
		}
		
		maos[jogador].addCartas(b.puxarCarta());
		
		// se passou de 21 ou cravou, encerra a participacao na rodada
		if (maos[jogador].totalDePontosAtual() >= 21) {
			parou[jogador] = true;
		}
		avancar();
		
		return true;
	}
	
	public boolean ficar(int jogador) {
		if (fim || jogador != vez) {
			return false;
		}
		
		parou[jogador] = true;
		avancar();
		return true;
	}
	
	private void avancar() {
		for (int k = 1; k <= qtdJogadores; k++) {
			int proximo = (vez + k) % qtdJogadores;
			if (!parou[proximo]) {
				vez = proximo;
				return;
			}
		}
		fim = true;
	}
	
	private int melhorPontuacao() {
		int melhor = -1;
		for (int i = 0; i < qtdJogadores; i++) {
			int pontos = maos[i].totalDePontosAtual();
			if (pontos <= 21 && pontos > melhor) {
				melhor = pontos;
			}
		}
		return melhor;
	}
	
	public String resultado(int jogador) {
		int melhor = melhorPontuacao();
		
		// se todo mundo estourou
		if (melhor == -1) {
			return "Empate";
		}
		
		if (maos[jogador].totalDePontosAtual() != melhor) {
			return "Você Perdeu!";
		}
		
		// se alguem empatou na melhor pontuacao
		for (int i = 0; i < qtdJogadores; i++) {
			if (i != jogador && maos[i].totalDePontosAtual() == melhor) {
				return "Empate";
			}
		}
		return "Você Ganhou!";
	}
}
