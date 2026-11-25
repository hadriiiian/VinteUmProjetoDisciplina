package logica;

import modelo.Mao;
import modelo.Baralho;
import modelo.Carta;

public class JogoSolo {
	private Baralho b;
	private Mao p;
	private Mao c;
	
	public Mao getP() {
		return p;
	}

	public Mao getC() {
		return c;
	}

	public void iniciar() {
		b = new Baralho();
		p = new Mao();
		c = new Mao();
		
		// duas cartas pro jogador
		p.addCartas(b.puxarCarta());
		p.addCartas(b.puxarCarta());
		
		// duas pro croupier (a primeira fica virada)
		c.addCartas(b.puxarCarta());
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
		return p.totalDePontosAtual() > 21;
	}

	public String resultado() {
		int pontosJogador = this.p.totalDePontosAtual();
		int pontosCpu = this.c.totalDePontosAtual();
				
		if (pontosJogador > 21) {
			return "Você Perdeu!";
		}
		if (pontosCpu > 21) {
			return "Você Ganhou!";
		}
		if (pontosJogador > pontosCpu) {
			return "Você Ganhou!";
		}
		if (pontosCpu > pontosJogador) {
			return "Você Perdeu!";
		}
		return "Empate!";
	}

	public void turnoCpuFacil() {
		// croupier puxa ate bater no minimo 15
		while (c.totalDePontosAtual() < 15) {
			cpuComprar();
		}
	}
	
	public void turnoCpuMedio() {
		// croupier puxa ate bater no minimo 17
		while (c.totalDePontosAtual() < 17) {
			cpuComprar();
		}
	}
	
	public void turnoCpuDificil() {
		// croupier puxa ate bater no minimo 15
		while (c.totalDePontosAtual() < 18) {
			cpuComprar();
		}
	}
}
