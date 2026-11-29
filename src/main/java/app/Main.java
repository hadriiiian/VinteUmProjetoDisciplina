package app;

import java.awt.EventQueue;

import dados.Persistencia;
import gui.FonteLoader;
import gui.TelaPrincipalDeslogada;
import logica.AuthService;
import logica.Sessao;
import rede.Protocolo;
import rede.Servidor;

public class Main {
	public static void main(String[] args) {
		if (args != null && args.length > 0 && "--servidor".equalsIgnoreCase(args[0])) {
			int porta = Protocolo.PORTA;
			if (args.length > 1) {
				try {
					porta = Integer.parseInt(args[1].trim());
				} catch (NumberFormatException ignored) {}
			}
			new Servidor(porta).iniciar();
			return;
		}

		FonteLoader.carregar();

		Persistencia persistencia = new Persistencia();
		persistencia.carregarCentral();
		AuthService.padrao();
		Sessao.sair();

		EventQueue.invokeLater(() -> {
			try {
				new TelaPrincipalDeslogada();
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}
}
