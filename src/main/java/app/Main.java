package app;

import java.awt.EventQueue;

import dados.Persistencia;
import gui.FonteLoader;
import gui.TelaPrincipalDeslogada;
import logica.AuthService;
import logica.Sessao;

public class Main {
	public static void main(String[] args) {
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
