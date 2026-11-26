package app;

import dados.Persistencia;
import logica.AdminController;
import modelo.Aviso;
import modelo.Central;


public class TesteAviso {

		public static void main(String[] args) {
			 AdminController controller = new AdminController();

		        // aviso para todos (idDestino = null)
		        System.out.println("Para todos: " + controller.enviarAviso("Manutenção", "O sistema para às 22h", null));

		        // aviso individual (jogador de id 3)
		        System.out.println("Individual: " + controller.enviarAviso("Parabéns", "Você subiu no ranking", 3));

		        // jogador que não existe: tem que dar erro
		        try {
		            controller.enviarAviso("Oi", "teste", 999);
		        } catch (Exception e) {
		            System.out.println("Erro esperado: " + e.getMessage());
		        }

		        // título vazio: tem que dar erro
		        try {
		            controller.enviarAviso("   ", "teste", null);
		        } catch (Exception e) {
		            System.out.println("Erro esperado: " + e.getMessage());
		        }

		        // confere o que ficou salvo
		        Central central = new Persistencia().carregarCentral();
		        for (Aviso aviso : central.getAvisos()) {
		            System.out.println(aviso);
		        }
		        System.out.println("Avisos do jogador 3: " + central.buscarAvisoPorJogador(3).size());
		        System.out.println("Avisos do jogador 1: " + central.buscarAvisoPorJogador(1).size());
		    }
		
		}
	

