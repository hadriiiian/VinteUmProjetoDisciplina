package logica;

import modelo.Mao;
import modelo.Baralho;
import modelo.Carta;

public class Jogo {
	private Baralho b;
	private Mao p;
	private Mao c;
	private Carta cartaCpuJogada;
	
	//getters
	public Mao getP() {
		return p;
	}

	public Mao getC() {
		return c;
	}
	
	public Carta getCartaCpuJogada() {
		return cartaCpuJogada;
	}

	public Carta iniciar() {
		//jogador
		b = new Baralho();
		p = new Mao();
		c = new Mao();
		
		p.addCartas(b.puxarCarta());
		p.addCartas(b.puxarCarta());
		
		//cpu
		Carta carta = b.puxarCarta();
		Carta cartaEscondida = b.puxarCarta();

		c.addCartas(carta);
		c.addCartas(cartaEscondida);
		
		
		return cartaEscondida;
	}
	
	public Carta jogadorComprar() {
		Carta carta = b.puxarCarta();
		p.addCartas(carta);

		cartaCpuJogada = b.puxarCarta();
		c.addCartas(cartaCpuJogada);
		
		return carta;
	}
}
