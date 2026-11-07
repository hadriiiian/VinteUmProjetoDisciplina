package logica;

import modelo.Mao;
import modelo.Baralho;
import modelo.Carta;

public class Jogo {
	private Baralho b;
	private Mao p;
	private Mao c;
	
	//getters
	public Mao getP() {
		return p;
	}

	public Mao getC() {
		return c;
	}

	public void iniciar() {
		//jogador
		b = new Baralho();
		p = new Mao();
		c = new Mao();
		
		p.addCartas(b.puxarCarta());
		p.addCartas(b.puxarCarta());
		
		//cpu
		Carta cartaEscondida = b.puxarCarta();

		c.addCartas(cartaEscondida);
		c.addCartas(b.puxarCarta());
		}
	
	public void jogadorComprar() {
		Carta carta = b.puxarCarta();
		p.addCartas(carta);
	}
	
	public void cpuComprar() {
		Carta carta = b.puxarCarta();
		c.addCartas(carta);
	}

	public boolean isEstourou() {
		return (p.totalDePontosAtual() > 21);
	}

	public String resultado() {
		int p = this.p.totalDePontosAtual();
		int c = this.c.totalDePontosAtual();
				
		if(p > 21)
			return "Você Perdeu!";
		if(c > 21)
			return "Você Ganhou!";
		if (p > c) 
			return "Você Ganhou!";
		if (c > p) 
			return "Você Perdeu!";
		return "Empate!";
	}

	public void turnoCpu() {
		while (c.totalDePontosAtual() < 17) {
			cpuComprar();
		}
	}
	
	
}
