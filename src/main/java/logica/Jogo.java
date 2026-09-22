package logica;

import modelo.Mao;
import modelo.Baralho;
import modelo.Carta;

public class Jogo {
	private Baralho b;
	private Mao p;
	private Mao c;
	
	public String iniciarJogo() {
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
		
		
		return cartaEscondida.toString();
	}
	
	public String jogadorComprar() {
		Carta carta = b.puxarCarta();
		p.addCartas(carta);
		c.addCartas(b.puxarCarta());
		return carta.toString();
	}
}
